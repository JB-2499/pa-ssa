
package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.Questao;
import br.edu.upe.passa.entity.dto.QuestaoRequestDTO;
import br.edu.upe.passa.entity.dto.QuestaoResponseDTO;
import br.edu.upe.passa.service.QuestaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questoes")
@RequiredArgsConstructor
public class QuestaoController {

    private final QuestaoService questaoService;

    @GetMapping
    public ResponseEntity<List<QuestaoResponseDTO>> listarTodas() {
        List<QuestaoResponseDTO> questoes = questaoService.listarTodas().stream()
                .map(QuestaoResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(questoes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestaoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(
                QuestaoResponseDTO.fromEntity(questaoService.buscarPorId(id))
        );
    }

    @PostMapping
    public ResponseEntity<QuestaoResponseDTO> salvar(
            @Valid @RequestBody QuestaoRequestDTO dto) {

        Questao salva = questaoService.salvar(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(QuestaoResponseDTO.fromEntity(salva));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestaoResponseDTO> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody QuestaoRequestDTO dto) {

        Questao atualizada = questaoService.atualizar(id, dto);

        return ResponseEntity.ok(QuestaoResponseDTO.fromEntity(atualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        questaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}