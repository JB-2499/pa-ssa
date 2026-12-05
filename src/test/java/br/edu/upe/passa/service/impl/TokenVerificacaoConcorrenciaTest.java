package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.Enum.Perfil;
import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.TokenVerificacaoRepository;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.service.TokenVerificacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TokenVerificacaoConcorrenciaTest {

    @Autowired
    private TokenVerificacaoService tokenService;

    @Autowired
    private TokenVerificacaoRepository tokenRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void duasRequisicoesSimultaneas_apenasUmaDeveValidarToken()
            throws Exception {

        Usuario usuario = criarUsuario();
        usuario = usuarioRepository.saveAndFlush(usuario);

        TokenVerificacao token = new TokenVerificacao();
        token.setUsuario(usuario);
        token.setTipo("VERIFICACAO_EMAIL");
        token.setCodigo(UUID.randomUUID().toString());
        token.setExpiraEm(LocalDateTime.now().plusHours(1));

        token = tokenRepository.saveAndFlush(token);

        String codigo = token.getCodigo();
        Integer tokenId = token.getId();
        Integer usuarioId = usuario.getId();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);

        try {
            Future<Boolean> primeira = executor.submit(() ->
                    tentarValidar(codigo, prontas, iniciar)
            );

            Future<Boolean> segunda = executor.submit(() ->
                    tentarValidar(codigo, prontas, iniciar)
            );

            assertTrue(
                    prontas.await(5, TimeUnit.SECONDS),
                    "As duas threads deveriam estar prontas"
            );

            iniciar.countDown();

            List<Boolean> resultados = List.of(
                    primeira.get(15, TimeUnit.SECONDS),
                    segunda.get(15, TimeUnit.SECONDS)
            );

            long sucessos = resultados.stream()
                    .filter(Boolean::booleanValue)
                    .count();

            long rejeicoes = resultados.stream()
                    .filter(resultado -> !resultado)
                    .count();

            assertEquals(
                    1,
                    sucessos,
                    "Somente uma requisição deve validar o token"
            );

            assertEquals(
                    1,
                    rejeicoes,
                    "A segunda requisição deve ser rejeitada"
            );

            TokenVerificacao tokenFinal = tokenRepository.findById(tokenId)
                    .orElseThrow();

            assertNotNull(
                    tokenFinal.getUsadoEm(),
                    "O token deve terminar marcado como utilizado"
            );

        } finally {
            iniciar.countDown();

            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);

            tokenRepository.deleteById(tokenId);
            usuarioRepository.deleteById(usuarioId);
        }
    }

    private boolean tentarValidar(
            String codigo,
            CountDownLatch prontas,
            CountDownLatch iniciar
    ) throws InterruptedException {

        prontas.countDown();

        if (!iniciar.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "As threads não foram liberadas para iniciar"
            );
        }

        try {
            tokenService.validar(codigo, "VERIFICACAO_EMAIL");
            return true;

        } catch (ResponseStatusException exception) {

            if (exception.getStatusCode().value() == 409) {
                return false;
            }

            throw exception;
        }
    }

    private Usuario criarUsuario() {
        String sufixo = UUID.randomUUID()
                .toString()
                .substring(0, 10);

        Usuario usuario = new Usuario();

        usuario.setNomeUsuario("concorrencia-" + sufixo);
        usuario.setEmail("concorrencia-" + sufixo + "@teste.com");
        usuario.setSenhaHash("senha-teste");
        usuario.setVerificado(true);
        usuario.setDataNascimento(LocalDate.of(2000, 1, 1));
        usuario.setEscola("Escola Teste");
        usuario.setSerie("3ª Série");
        usuario.setPerfil(Perfil.ALUNO);

        return usuario;
    }
}