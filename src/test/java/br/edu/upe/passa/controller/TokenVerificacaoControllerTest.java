package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.TokenVerificacaoRequestDTO;
import br.edu.upe.passa.entity.dto.TokenVerificacaoResponseDTO;
import br.edu.upe.passa.service.TokenVerificacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenVerificacaoControllerTest {

    @Mock
    private TokenVerificacaoService tokenService;

    @InjectMocks
    private TokenVerificacaoController controller;

    @Test
    void gerar_verificacaoEmail_deveRetornarDadosDoToken() {
        Usuario usuario = new Usuario();
        usuario.setId(1);

        TokenVerificacao token = criarToken(
                usuario,
                "VERIFICACAO_EMAIL",
                null
        );

        when(tokenService.gerar(1, "VERIFICACAO_EMAIL", null))
                .thenReturn(token);

        TokenVerificacaoRequestDTO request =
                new TokenVerificacaoRequestDTO(
                        1,
                        "VERIFICACAO_EMAIL",
                        null
                );

        TokenVerificacaoResponseDTO response =
                controller.gerar(request);

        assertNotNull(response);
        assertEquals(10, response.id());
        assertEquals(1, response.usuarioId());
        assertEquals("VERIFICACAO_EMAIL", response.tipo());
        assertNotNull(response.expiraEm());
        assertNull(response.usadoEm());

        verify(tokenService).gerar(
                1,
                "VERIFICACAO_EMAIL",
                null
        );
    }

    @Test
    void gerar_trocaEmail_deveEncaminharNovoEmailAoService() {
        Usuario usuario = new Usuario();
        usuario.setId(1);

        TokenVerificacao token = criarToken(
                usuario,
                "TROCA_EMAIL",
                "novo@email.com"
        );

        when(tokenService.gerar(
                1,
                "TROCA_EMAIL",
                "novo@email.com"
        )).thenReturn(token);

        TokenVerificacaoRequestDTO request =
                new TokenVerificacaoRequestDTO(
                        1,
                        "TROCA_EMAIL",
                        "novo@email.com"
                );

        TokenVerificacaoResponseDTO response =
                controller.gerar(request);

        assertEquals("TROCA_EMAIL", response.tipo());

        verify(tokenService).gerar(
                1,
                "TROCA_EMAIL",
                "novo@email.com"
        );
    }

    @Test
    void gerar_respostaNaoDeveExporCodigoNemEmailNovo() {
        Usuario usuario = new Usuario();
        usuario.setId(1);

        TokenVerificacao token = criarToken(
                usuario,
                "VERIFICACAO_EMAIL",
                null
        );

        when(tokenService.gerar(1, "VERIFICACAO_EMAIL", null))
                .thenReturn(token);

        TokenVerificacaoResponseDTO response =
                controller.gerar(
                        new TokenVerificacaoRequestDTO(
                                1,
                                "VERIFICACAO_EMAIL",
                                null
                        )
                );

        assertNotNull(response);

        assertEquals(10, response.id());
        assertEquals(1, response.usuarioId());
        assertEquals("VERIFICACAO_EMAIL", response.tipo());

        // O DTO não possui campos para código ou emailNovo.
        assertEquals(
                5,
                TokenVerificacaoResponseDTO.class
                        .getRecordComponents().length
        );
    }

    private TokenVerificacao criarToken(
            Usuario usuario,
            String tipo,
            String emailNovo
    ) {
        TokenVerificacao token = new TokenVerificacao();

        token.setId(10);
        token.setUsuario(usuario);
        token.setTipo(tipo);
        token.setCodigo("codigo-secreto");
        token.setEmailNovo(emailNovo);
        token.setExpiraEm(LocalDateTime.now().plusHours(24));

        return token;
    }
}