package br.edu.upe.passa;

import br.edu.upe.passa.entity.Enum.Perfil;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Evidência do checkpoint 4: dado inválido (400), sem login (401),
 * sem permissão (403) e acesso permitido (200/201).
 *
 * Usa o banco configurado no .env. A classe é @Transactional: tudo que cada
 * teste grava é desfeito no fim dele, então o banco não fica sujo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SegurancaApiTest {

    private static final String SENHA = "123456";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    // ---------- 401: sem autenticação ----------

    @Test
    void semToken_rotaProtegida_retorna401() throws Exception {
        mvc.perform(get("/api/areas"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("\"status\":401")));
    }

    @Test
    void tokenInvalido_retorna401() throws Exception {
        mvc.perform(get("/api/areas").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginComSenhaErrada_retorna401() throws Exception {
        Usuario aluno = criarUsuario(Perfil.ALUNO);

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"email\":\"%s\",\"senha\":\"senhaerrada\"}", aluno.getEmail())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginCorreto_retorna200ComToken() throws Exception {
        Usuario aluno = criarUsuario(Perfil.ALUNO);

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"email\":\"%s\",\"senha\":\"%s\"}", aluno.getEmail(), SENHA)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"token\"")));
    }

    // ---------- 400: dado inválido ----------

    @Test
    void cadastroComDadosInvalidos_retorna400ComCamposInvalidos() throws Exception {
        String corpo = """
                {"nomeUsuario":"","email":"invalido","senha":"1",
                 "dataNascimento":"2999-01-01","escola":"","serie":""}
                """;

        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("\"status\":400")))
                .andExpect(content().string(containsString("camposInvalidos")))
                .andExpect(content().string(containsString("\"campo\":\"email\"")));
    }

    @Test
    void adminCriandoAreaComNomeEmBranco_retorna400() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ADMIN));

        mvc.perform(post("/api/areas")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("\"campo\":\"nome\"")));
    }

    // ---------- 403: sem permissão ----------

    @Test
    void aluno_naoCriaArea_retorna403() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ALUNO));

        mvc.perform(post("/api/areas")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Aluno tentando criar\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("\"status\":403")));
    }

    @Test
    void aluno_naoListaTodosOsUsuarios_retorna403() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ALUNO));

        mvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
    }

    @Test
    void aluno_naoLeDadosDeOutroAluno_retorna403() throws Exception {
        Usuario a = criarUsuario(Perfil.ALUNO);
        Usuario b = criarUsuario(Perfil.ALUNO);

        mvc.perform(get("/api/usuarios/" + b.getId()).header(HttpHeaders.AUTHORIZATION, tokenDe(a)))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_naoLeDadosPessoaisDeAluno_retorna403() throws Exception {
        Usuario admin = criarUsuario(Perfil.ADMIN);
        Usuario aluno = criarUsuario(Perfil.ALUNO);

        mvc.perform(get("/api/usuarios/" + aluno.getId()).header(HttpHeaders.AUTHORIZATION, tokenDe(admin)))
                .andExpect(status().isForbidden());
    }

    // ---------- 200 / 201: acesso permitido ----------

    @Test
    void aluno_leConteudo_retorna200() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ALUNO));

        mvc.perform(get("/api/areas").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk());
    }

    @Test
    void admin_criaArea_retorna201() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ADMIN));

        mvc.perform(post("/api/areas")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"nome\":\"Area teste %s\"}", UUID.randomUUID().toString().substring(0, 8))))
                .andExpect(status().isCreated());
    }

    @Test
    void admin_listaTodosOsUsuarios_retorna200() throws Exception {
        String token = tokenDe(criarUsuario(Perfil.ADMIN));

        mvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk());
    }

    // ---------- apoio ----------

    private Usuario criarUsuario(Perfil perfil) {
        String sufixo = UUID.randomUUID().toString().substring(0, 10);
        Usuario u = new Usuario();
        u.setNomeUsuario("teste-" + sufixo);
        u.setEmail("t" + sufixo + "@teste.com");
        u.setSenhaHash(passwordEncoder.encode(SENHA));
        u.setVerificado(true);
        u.setDataNascimento(LocalDate.of(2008, 5, 10));
        u.setEscola("Escola Teste");
        u.setSerie("3ª Série");
        u.setPerfil(perfil);
        return usuarioRepository.save(u);
    }

    private String tokenDe(Usuario usuario) {
        return "Bearer " + jwtService.gerar(usuario);
    }

    private static String json(String modelo, Object... valores) {
        return String.format(modelo, valores);
    }
}