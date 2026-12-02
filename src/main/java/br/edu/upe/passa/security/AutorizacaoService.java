package br.edu.upe.passa.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AutorizacaoService {

    public Integer usuarioLogadoId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado usuario) {
            return usuario.id();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária");
    }

    public void exigirDono(Integer donoId) {
        if (!usuarioLogadoId().equals(donoId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você só pode acessar os seus próprios dados");
        }
    }
}