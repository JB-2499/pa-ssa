package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.TokenVerificacaoRepository;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.AutorizacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenVerificacaoServiceImplTest {

    @Mock
    private TokenVerificacaoRepository tokenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AutorizacaoService autorizacao;

    @InjectMocks
    private TokenVerificacaoServiceImpl service;

    // =========================
    // TESTES DE VALIDAÇÃO
    // =========================

    @Test
    void tokenDeVerificacaoEmail_naoPodeSerUsadoParaResetSenha() {
        TokenVerificacao token = new TokenVerificacao();
        token.setCodigo("token-teste");
        token.setTipo("VERIFICACAO_EMAIL");
        token.setExpiraEm(LocalDateTime.now().plusHours(1));

        when(tokenRepository.findByCodigoParaAtualizacao("token-teste"))
                .thenReturn(Optional.of(token));

        assertThrows(ResponseStatusException.class,
                () -> service.validar("token-teste", "RESET_SENHA"));

        assertNull(token.getUsadoEm());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void tokenDoTipoCorreto_deveSerAceito() {
        TokenVerificacao token = new TokenVerificacao();
        token.setCodigo("token-correto");
        token.setTipo("RESET_SENHA");
        token.setExpiraEm(LocalDateTime.now().plusHours(1));

        when(tokenRepository.findByCodigoParaAtualizacao("token-correto"))
                .thenReturn(Optional.of(token));

        when(tokenRepository.save(token))
                .thenReturn(token);

        TokenVerificacao resultado =
                service.validar("token-correto", "RESET_SENHA");

        assertNotNull(resultado.getUsadoEm());
        verify(tokenRepository).save(token);
    }

    @Test
    void tokenJaUtilizado_naoPodeSerValidadoNovamente() {
        TokenVerificacao token = new TokenVerificacao();
        token.setCodigo("token-usado");
        token.setTipo("RESET_SENHA");
        token.setExpiraEm(LocalDateTime.now().plusHours(1));
        token.setUsadoEm(LocalDateTime.now());

        when(tokenRepository.findByCodigoParaAtualizacao("token-usado"))
                .thenReturn(Optional.of(token));

        assertThrows(ResponseStatusException.class,
                () -> service.validar("token-usado", "RESET_SENHA"));

        verify(tokenRepository, never()).save(any());
    }

    @Test
    void tokenExpirado_naoPodeSerValidado() {
        TokenVerificacao token = new TokenVerificacao();
        token.setCodigo("token-expirado");
        token.setTipo("RESET_SENHA");
        token.setExpiraEm(LocalDateTime.now().minusHours(1));

        when(tokenRepository.findByCodigoParaAtualizacao("token-expirado"))
                .thenReturn(Optional.of(token));

        assertThrows(ResponseStatusException.class,
                () -> service.validar("token-expirado", "RESET_SENHA"));

        verify(tokenRepository, never()).save(any());
    }

    // =========================
    // TESTES DE GERAÇÃO
    // =========================

    @Test
    void gerar_comTipoInvalido_deveRejeitar() {
        assertThrows(ResponseStatusException.class,
                () -> service.gerar(1, "TIPO_INVALIDO", null));

        verify(usuarioRepository, never()).findById(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void gerar_trocaEmailSemEmailNovo_deveRejeitar() {
        assertThrows(ResponseStatusException.class,
                () -> service.gerar(1, "TROCA_EMAIL", null));

        assertThrows(ResponseStatusException.class,
                () -> service.gerar(1, "TROCA_EMAIL", "   "));

        verify(usuarioRepository, never()).findById(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void gerar_verificacaoEmailComEmailNovo_deveRejeitar() {
        assertThrows(ResponseStatusException.class,
                () -> service.gerar(
                        1,
                        "VERIFICACAO_EMAIL",
                        "novo@email.com"
                ));

        verify(usuarioRepository, never()).findById(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void gerar_resetSenhaPeloFluxoGenerico_deveRejeitar() {
        assertThrows(ResponseStatusException.class,
                () -> service.gerar(1, "RESET_SENHA", null));

        verify(usuarioRepository, never()).findById(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void gerar_trocaEmailComEmailJaCadastrado_deveRejeitar() {
        when(usuarioRepository.existsByEmail("existente@email.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.gerar(
                        1,
                        "TROCA_EMAIL",
                        "existente@email.com"
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(usuarioRepository, never()).findById(any());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void gerar_verificacaoEmailValida_deveSalvarToken() {
        Usuario usuario = new Usuario();
        usuario.setId(1);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(tokenRepository.save(any(TokenVerificacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime antes = LocalDateTime.now();

        TokenVerificacao resultado =
                service.gerar(1, "VERIFICACAO_EMAIL", null);

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(resultado.getCodigo());
        assertFalse(resultado.getCodigo().isBlank());
        assertEquals("VERIFICACAO_EMAIL", resultado.getTipo());
        assertEquals(usuario, resultado.getUsuario());
        assertNull(resultado.getEmailNovo());

        assertFalse(resultado.getExpiraEm().isBefore(antes.plusHours(24)));
        assertFalse(resultado.getExpiraEm().isAfter(depois.plusHours(24)));

        verify(tokenRepository).save(any(TokenVerificacao.class));
    }

    @Test
    void gerar_trocaEmailValida_deveSalvarToken() {
        Usuario usuario = new Usuario();
        usuario.setId(1);

        when(usuarioRepository.existsByEmail("novo@email.com"))
                .thenReturn(false);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(tokenRepository.save(any(TokenVerificacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TokenVerificacao resultado =
                service.gerar(1, "TROCA_EMAIL", "novo@email.com");

        assertNotNull(resultado.getCodigo());
        assertEquals("TROCA_EMAIL", resultado.getTipo());
        assertEquals("novo@email.com", resultado.getEmailNovo());
        assertEquals(usuario, resultado.getUsuario());

        verify(tokenRepository).save(any(TokenVerificacao.class));
    }
}