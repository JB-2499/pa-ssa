package br.edu.upe.passa.security;

import br.edu.upe.passa.entity.Enum.Perfil;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInicializador implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email:}")
    private String email;

    @Value("${admin.senha:}")
    private String senha;

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || senha.isBlank()) {
            log.info("ADMIN_EMAIL/ADMIN_SENHA não definidos: nenhum admin criado na subida.");
            return;
        }

        usuarioRepository.findByEmail(email).ifPresentOrElse(
                existente -> {
                    if (existente.getPerfil() != Perfil.ADMIN) {
                        existente.setPerfil(Perfil.ADMIN);
                        usuarioRepository.save(existente);
                        log.info("Usuário {} promovido a ADMIN.", email);
                    }
                },
                () -> {
                    Usuario admin = new Usuario();
                    admin.setNomeUsuario(nomeLivre());
                    admin.setEmail(email);
                    admin.setSenhaHash(passwordEncoder.encode(senha));
                    admin.setVerificado(true);
                    admin.setDataNascimento(LocalDate.of(2000, 1, 1));
                    admin.setEscola("Administração");
                    admin.setSerie("Admin");
                    admin.setPerfil(Perfil.ADMIN);
                    usuarioRepository.save(admin);
                    log.info("Admin {} criado.", email);
                });
    }

    private String nomeLivre() {
        String nome = "admin";
        int n = 1;
        while (usuarioRepository.existsByNomeUsuario(nome)) {
            nome = "admin" + n++;
        }
        return nome;
    }
}