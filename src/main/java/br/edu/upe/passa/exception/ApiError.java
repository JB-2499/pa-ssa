package br.edu.upe.passa.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import java.time.Instant;
import java.util.List;

public record ApiError(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoInvalido> camposInvalidos
) {

    public record CampoInvalido(String campo, String mensagem) {
    }

    public static ApiError de(HttpStatusCode status, String mensagem, String caminho,
                              List<CampoInvalido> camposInvalidos) {
        HttpStatus conhecido = HttpStatus.resolve(status.value());
        String erro = conhecido != null ? conhecido.getReasonPhrase() : "Erro";
        return new ApiError(Instant.now(), status.value(), erro, mensagem, caminho, camposInvalidos);
    }
}
