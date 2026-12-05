
package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.repository.TokenVerificacaoRepository;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.AutorizacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
}
