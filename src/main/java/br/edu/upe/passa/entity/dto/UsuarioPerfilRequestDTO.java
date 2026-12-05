package br.edu.upe.passa.entity.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UsuarioPerfilRequestDTO(
        @NotBlank @Size(max = 50) String nomeUsuario,
        @NotNull @Past LocalDate dataNascimento,
        @NotBlank @Size(max = 150) String escola,
        @NotBlank String serie
) {
}