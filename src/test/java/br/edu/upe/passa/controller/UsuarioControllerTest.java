package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.UsuarioResponseDTO;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private AutorizacaoService autorizacao;

    @InjectMocks
    private UsuarioController controller;

    @Test
    void confirmarEmail_deveDelegarOperacaoAoService() {
        Usuario usuario = criarUsuario();
        usuario.setVerificado(true);

        when(usuarioService.confirmarEmail("codigo-teste"))
                .thenReturn(usuario);

        UsuarioResponseDTO response =
                controller.confirmarEmail("codigo-teste");

        assertNotNull(response);
        assertEquals(1, response.id());
        assertEquals("usuario@email.com", response.email());
        assertTrue(response.verificado());

        verify(usuarioService).confirmarEmail("codigo-teste");
    }

    @Test
    void trocarEmail_deveDelegarOperacaoAoService() {
        Usuario usuario = criarUsuario();
        usuario.setEmail("novo@email.com");

        when(usuarioService.trocarEmail("codigo-teste"))
                .thenReturn(usuario);

        UsuarioResponseDTO response =
                controller.trocarEmail("codigo-teste");

        assertNotNull(response);
        assertEquals("novo@email.com", response.email());

        verify(usuarioService).trocarEmail("codigo-teste");
    }

    @Test
    void confirmarEmail_quandoServiceRejeitarDevePropagarErro() {
        org.springframework.web.server.ResponseStatusException erro =
                new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "Token incompatível"
                );

        when(usuarioService.confirmarEmail("codigo-invalido"))
                .thenThrow(erro);

        var exception = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> controller.confirmarEmail("codigo-invalido")
        );

        assertEquals(400, exception.getStatusCode().value());

        verify(usuarioService).confirmarEmail("codigo-invalido");
    }

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();

        usuario.setId(1);
        usuario.setNomeUsuario("usuarioTeste");
        usuario.setEmail("usuario@email.com");
        usuario.setSenhaHash("hash-senha");
        usuario.setVerificado(false);
        usuario.setSerie("3ª Série");

        return usuario;
    }
}