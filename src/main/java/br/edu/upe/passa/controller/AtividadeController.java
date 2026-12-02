package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.AtividadeRequestDTO;
import br.edu.upe.passa.entity.dto.AtividadeResponseDTO;
import br.edu.upe.passa.entity.Atividade;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.AtividadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/atividades")
@RequiredArgsConstructor
public class AtividadeController {

    private final AtividadeService atividadeService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtividadeResponseDTO registrar(@Valid @RequestBody AtividadeRequestDTO dto) {
        autorizacao.exigirDono(dto.usuarioId());
        Atividade atividade = atividadeService.registrar(
                dto.usuarioId(), dto.areaId(), dto.tipo(), dto.ocorridaEm());
        return AtividadeResponseDTO.fromEntity(atividade);
    }

    @GetMapping("/{id}")
    public AtividadeResponseDTO buscarPorId(@PathVariable Integer id) {
        Atividade atividade = atividadeService.buscarPorId(id);
        autorizacao.exigirDono(atividade.getUsuario().getId());
        return AtividadeResponseDTO.fromEntity(atividade);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<AtividadeResponseDTO> listarPorUsuario(@PathVariable Integer usuarioId) {
        autorizacao.exigirDono(usuarioId);
        return atividadeService.listarPorUsuario(usuarioId).stream()
                .map(AtividadeResponseDTO::fromEntity)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(atividadeService.buscarPorId(id).getUsuario().getId());
        atividadeService.deletar(id);
    }
}