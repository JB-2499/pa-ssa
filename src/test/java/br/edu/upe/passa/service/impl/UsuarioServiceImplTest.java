package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.TokenVerificacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AutorizacaoService autorizacao;

    @Mock
    private TokenVerificacaoService tokenVerificacaoService;

    @InjectMocks
    private UsuarioServiceImpl service;

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNomeUsuario("usuarioTeste");
        usuario.setEmail("usuario@email.com");
        usuario.setSenhaHash("senha-antiga");
        usuario.setVerificado(false);
        usuario.setSerie("3ª Série");

        return usuario;
    }

    private TokenVerificacao criarToken(Usuario usuario, String emailNovo) {
        TokenVerificacao token = new TokenVerificacao();
        token.setCodigo("token-teste");
        token.setUsuario(usuario);
        token.setEmailNovo(emailNovo);

        return token;
    }

    // CONFIRMAÇÃO DE EMAIL

    @Test
    void confirmarEmail_comTokenCorreto_deveVerificarUsuario() {
        Usuario usuario = criarUsuario();
        TokenVerificacao token = criarToken(usuario, null);

        when(tokenVerificacaoService.validar(
                "token-teste", "VERIFICACAO_EMAIL"))
                .thenReturn(token);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = service.confirmarEmail("token-teste");

        assertTrue(resultado.getVerificado());
        verify(tokenVerificacaoService)
                .validar("token-teste", "VERIFICACAO_EMAIL");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void confirmarEmail_comTokenIncompativel_deveRejeitar() {
        when(tokenVerificacaoService.validar(
                "token-teste", "VERIFICACAO_EMAIL"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tipo de token incompatível"
                ));

        assertThrows(ResponseStatusException.class,
                () -> service.confirmarEmail("token-teste"));

        verifyNoInteractions(usuarioRepository);
    }

    // REDEFINIÇÃO DE SENHA

    @Test
    void redefinirSenha_comTokenCorreto_deveAtualizarSenha() {
        Usuario usuario = criarUsuario();
        TokenVerificacao token = criarToken(usuario, null);

        when(tokenVerificacaoService.validar(
                "token-teste", "RESET_SENHA"))
                .thenReturn(token);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.encode("novaSenha123"))
                .thenReturn("senha-codificada");

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado =
                service.redefinirSenha("token-teste", "novaSenha123");

        assertEquals("senha-codificada", resultado.getSenhaHash());

        verify(tokenVerificacaoService)
                .validar("token-teste", "RESET_SENHA");

        verify(passwordEncoder).encode("novaSenha123");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void redefinirSenha_comTokenIncompativel_deveRejeitar() {
        when(tokenVerificacaoService.validar(
                "token-teste", "RESET_SENHA"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tipo de token incompatível"
                ));

        assertThrows(ResponseStatusException.class,
                () -> service.redefinirSenha(
                        "token-teste", "novaSenha123"
                ));

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(passwordEncoder);
    }

    // TROCA DE EMAIL

    @Test
    void trocarEmail_comTokenCorreto_deveAtualizarEmail() {
        Usuario usuario = criarUsuario();
        TokenVerificacao token =
                criarToken(usuario, "novo@email.com");

        when(tokenVerificacaoService.validar(
                "token-teste", "TROCA_EMAIL"))
                .thenReturn(token);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.existsByEmail("novo@email.com"))
                .thenReturn(false);

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        Usuario resultado = service.trocarEmail("token-teste");

        assertEquals("novo@email.com", resultado.getEmail());

        verify(tokenVerificacaoService)
                .validar("token-teste", "TROCA_EMAIL");

        verify(autorizacao).exigirDono(1);
        verify(usuarioRepository).existsByEmail("novo@email.com");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void trocarEmail_comTokenDeOutroUsuario_deveRejeitar() {
        Usuario outroUsuario = criarUsuario();
        outroUsuario.setId(2);

        TokenVerificacao token =
                criarToken(outroUsuario, "novo@email.com");

        when(tokenVerificacaoService.validar(
                "token-teste", "TROCA_EMAIL"))
                .thenReturn(token);

        doThrow(new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Você só pode acessar os seus próprios dados"
        )).when(autorizacao).exigirDono(2);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.trocarEmail("token-teste")
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verify(autorizacao).exigirDono(2);
        verify(usuarioRepository, never()).save(any());
        verify(usuarioRepository, never()).existsByEmail(anyString());
    }

    @Test
    void trocarEmail_semEmailNovo_deveRejeitar() {
        Usuario usuario = criarUsuario();
        TokenVerificacao token = criarToken(usuario, null);

        when(tokenVerificacaoService.validar(
                "token-teste", "TROCA_EMAIL"))
                .thenReturn(token);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.trocarEmail("token-teste")
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(usuarioRepository, never()).save(any());
        verify(usuarioRepository, never()).existsByEmail(anyString());
    }

    @Test
    void trocarEmail_comEmailJaCadastrado_deveRejeitar() {
        Usuario usuario = criarUsuario();
        TokenVerificacao token =
                criarToken(usuario, "existente@email.com");

        when(tokenVerificacaoService.validar(
                "token-teste", "TROCA_EMAIL"))
                .thenReturn(token);

        when(usuarioRepository.findById(1))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.existsByEmail("existente@email.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.trocarEmail("token-teste")
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        assertEquals("usuario@email.com", usuario.getEmail());

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void trocarEmail_comTokenIncompativel_deveRejeitar() {
        when(tokenVerificacaoService.validar(
                "token-teste", "TROCA_EMAIL"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tipo de token incompatível"
                ));

        assertThrows(ResponseStatusException.class,
                () -> service.trocarEmail("token-teste"));

        verifyNoInteractions(usuarioRepository);
    }
}