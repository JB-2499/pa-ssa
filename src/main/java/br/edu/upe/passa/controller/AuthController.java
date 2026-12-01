package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.LoginRequestDTO;
import br.edu.upe.passa.entity.dto.LoginResponseDTO;
import br.edu.upe.passa.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO dto) {
        return authService.login(dto);
    }
}