package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.TentativaRequestDTO;
import br.edu.upe.passa.entity.dto.TentativaResponseDTO;
import br.edu.upe.passa.entity.Tentativa;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.TentativaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tentativas")
@RequiredArgsConstructor
public class TentativaController {

    private final TentativaService tentativaService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TentativaResponseDTO iniciar(@Valid @RequestBody TentativaRequestDTO dto) {
        autorizacao.exigirDono(dto.usuarioId());
        Tentativa tentativa = tentativaService.iniciar(dto.usuarioId(), dto.simuladoId(), dto.provaId());
        return TentativaResponseDTO.fromEntity(tentativa);
    }

    @GetMapping("/{id}")
    public TentativaResponseDTO buscarPorId(@PathVariable Integer id) {
        Tentativa tentativa = tentativaService.buscarPorId(id);
        autorizacao.exigirDono(tentativa.getUsuario().getId());
        return TentativaResponseDTO.fromEntity(tentativa);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<TentativaResponseDTO> listarPorUsuario(@PathVariable Integer usuarioId) {
        autorizacao.exigirDono(usuarioId);
        return tentativaService.listarPorUsuario(usuarioId).stream()
                .map(TentativaResponseDTO::fromEntity)
                .toList();
    }

    @PatchMapping("/{id}/finalizar")
    public TentativaResponseDTO finalizar(@PathVariable Integer id) {
        autorizacao.exigirDono(tentativaService.buscarPorId(id).getUsuario().getId());
        return TentativaResponseDTO.fromEntity(tentativaService.finalizar(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(tentativaService.buscarPorId(id).getUsuario().getId());
        tentativaService.deletar(id);
    }
}
