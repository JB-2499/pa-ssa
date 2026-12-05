package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.TopicoRequestDTO;
import br.edu.upe.passa.entity.dto.TopicoResponseDTO;
import br.edu.upe.passa.service.TopicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topicos")
@RequiredArgsConstructor
public class TopicoController {

    private final TopicoService topicoService;

    @GetMapping
    public ResponseEntity<List<TopicoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(
                topicoService.listarTodos().stream()
                        .map(TopicoResponseDTO::fromEntity)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(
                TopicoResponseDTO.fromEntity(topicoService.buscarPorId(id))
        );
    }

    @PostMapping
    public ResponseEntity<TopicoResponseDTO> salvar(
            @Valid @RequestBody TopicoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TopicoResponseDTO.fromEntity(topicoService.salvar(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody TopicoRequestDTO dto) {

        return ResponseEntity.ok(
                TopicoResponseDTO.fromEntity(topicoService.atualizar(id, dto))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        topicoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}