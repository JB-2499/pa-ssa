package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.LoginRequestDTO;
import br.edu.upe.passa.entity.dto.LoginResponseDTO;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO dto) {
        // Mesma mensagem para email inexistente e senha errada: não revela quais emails existem.
        Usuario usuario = usuarioRepository.findByEmail(dto.email())
                .filter(u -> passwordEncoder.matches(dto.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos"));

        return new LoginResponseDTO(jwtService.gerar(usuario), "Bearer", jwtService.getExpiracaoMinutos());
    }
}