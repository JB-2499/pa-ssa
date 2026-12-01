package br.edu.upe.passa.entity.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UsuarioRequestDTO(
        @NotBlank @Size(max = 50) String nomeUsuario,
        @NotBlank @Email @Size(max = 50) String email,
        @NotBlank @Size(min = 6, max = 72) String senha,
        @NotNull @Past LocalDate dataNascimento,
        @NotBlank @Size(max = 150) String escola,
        @NotBlank String serie
) {
}