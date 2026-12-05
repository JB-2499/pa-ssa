
package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.TokenVerificacaoRepository;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.TokenVerificacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenVerificacaoServiceImpl implements TokenVerificacaoService {

    private static final List<String> TIPOS_VALIDOS =
            List.of("VERIFICACAO_EMAIL", "RESET_SENHA", "TROCA_EMAIL");

    private static final long VALIDADE_HORAS = 24;

    private final TokenVerificacaoRepository tokenVerificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AutorizacaoService autorizacao;

    @Override
    @Transactional
    public TokenVerificacao gerar(Integer usuarioId, String tipo, String emailNovo) {

        autorizacao.exigirDono(usuarioId);

        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de token inválido"
            );
        }

        // A recuperação de senha terá um fluxo próprio,
        // pois precisa funcionar para usuários não autenticados.
        if ("RESET_SENHA".equals(tipo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A recuperação de senha deve utilizar o fluxo específico"
            );
        }

        if ("TROCA_EMAIL".equals(tipo)) {

            if (emailNovo == null || emailNovo.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "O novo e-mail é obrigatório"
                );
            }

            if (usuarioRepository.existsByEmail(emailNovo)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Este e-mail já está cadastrado"
                );
            }

        } else if (emailNovo != null && !emailNovo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Este tipo de token não aceita um novo e-mail"
            );
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        TokenVerificacao token = new TokenVerificacao();
        token.setUsuario(usuario);
        token.setTipo(tipo);
        token.setCodigo(UUID.randomUUID().toString());
        token.setEmailNovo(emailNovo);
        token.setExpiraEm(LocalDateTime.now().plusHours(VALIDADE_HORAS));

        return tokenVerificacaoRepository.save(token);
    }

    @Override
    @Transactional
    public TokenVerificacao validar(String codigo, String tipoEsperado) {

        if (!TIPOS_VALIDOS.contains(tipoEsperado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de operação inválido"
            );
        }

        TokenVerificacao token = tokenVerificacaoRepository
                .findByCodigoParaAtualizacao(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Token não encontrado"
                ));

        if (!tipoEsperado.equals(token.getTipo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de token incompatível com a operação"
            );
        }

        if (token.getUsadoEm() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este token já foi utilizado"
            );
        }

        if (!token.getExpiraEm().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "Este token expirou"
            );
        }

        token.setUsadoEm(LocalDateTime.now());

        return tokenVerificacaoRepository.save(token);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TokenVerificacao> listarPorUsuario(Integer usuarioId) {

        autorizacao.exigirDono(usuarioId);

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuário não encontrado"
            );
        }

        return tokenVerificacaoRepository.findByUsuarioId(usuarioId);
    }
}