package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.RedefinirSenhaRequestDTO;
import br.edu.upe.passa.entity.dto.UsuarioPerfilRequestDTO;
import br.edu.upe.passa.entity.dto.UsuarioRequestDTO;
import br.edu.upe.passa.entity.dto.UsuarioResponseDTO;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponseDTO criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        return UsuarioResponseDTO.fromEntity(usuarioService.criar(dto));
    }

    @GetMapping
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioService.listarTodos().stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Integer id) {
        return UsuarioResponseDTO.fromEntity(usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioPerfilRequestDTO dto) {

        return UsuarioResponseDTO.fromEntity(usuarioService.atualizar(id, dto));
    }

    @PostMapping("/confirmar-email")
    public UsuarioResponseDTO confirmarEmail(@RequestParam String codigo) {
        return UsuarioResponseDTO.fromEntity(
                usuarioService.confirmarEmail(codigo)
        );
    }

    @PostMapping("/redefinir-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenha(
            @Valid @RequestBody RedefinirSenhaRequestDTO dto) {

        usuarioService.redefinirSenha(dto.codigo(), dto.novaSenha());
    }

    @PostMapping("/trocar-email")
    public UsuarioResponseDTO trocarEmail(@RequestParam String codigo) {
        return UsuarioResponseDTO.fromEntity(
                usuarioService.trocarEmail(codigo)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(id);
        usuarioService.deletar(id);
    }
}