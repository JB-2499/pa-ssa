package br.edu.upe.passa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Login deve rejeitar campos obrigatórios vazios")
    void deveRejeitarLoginComCamposVazios() throws Exception {
        String body = """
                {
                    "email": "",
                    "senha": ""
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Cadastro deve rejeitar dados inválidos")
    void deveRejeitarCadastroComDadosInvalidos() throws Exception {
        String body = """
                {
                    "nomeUsuario": "",
                    "email": "email-invalido",
                    "senha": "123",
                    "dataNascimento": "2020-01-01",
                    "escola": "",
                    "serie": ""
                }
                """;

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Listagem de usuários deve exigir autenticação")
    void deveBloquearListagemDeUsuariosSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Geração de tokens deve exigir autenticação")
    void deveBloquearGeracaoDeTokenSemAutenticacao() throws Exception {
        String body = """
                {
                    "usuarioId": 1,
                    "tipo": "VERIFICACAO_EMAIL"
                }
                """;

        mockMvc.perform(post("/api/tokens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Confirmação de e-mail deve exigir o código")
    void deveRejeitarConfirmacaoDeEmailSemCodigo() throws Exception {
        mockMvc.perform(post("/api/usuarios/confirmar-email"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Troca de e-mail deve exigir autenticação")
    void deveBloquearTrocaDeEmailSemAutenticacao() throws Exception {
        mockMvc.perform(post("/api/usuarios/trocar-email")
                        .param("codigo", "token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Consulta de áreas deve exigir autenticação")
    void deveBloquearConsultaDeAreasSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/areas"))
                .andExpect(status().isUnauthorized());
    }
}