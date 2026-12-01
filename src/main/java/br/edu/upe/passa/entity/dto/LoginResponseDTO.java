package br.edu.upe.passa.entity.dto;

public record LoginResponseDTO(String token, String tipo, long expiraEmMinutos) {
}