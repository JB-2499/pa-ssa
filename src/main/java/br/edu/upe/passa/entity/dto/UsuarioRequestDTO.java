package br.edu.upe.passa.entity.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UsuarioRequestDTO(
        @NotBlank @Size(max = 100) String nomeUsuario,
        @NotBlank @Email String email,
        @NotBlank String senha,
        @NotNull @Past LocalDate dataNascimento,
        @NotBlank String escola,
        @NotBlank String serie
) {
}