package br.edu.upe.passa.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaRequestDTO(
        @NotBlank String codigo,
        @NotBlank @Size(min = 6, max = 72) String novaSenha
) {
}