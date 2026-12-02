package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.SimuladoRequestDTO;
import br.edu.upe.passa.entity.dto.SimuladoResponseDTO;
import br.edu.upe.passa.entity.Simulado;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.SimuladoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/simulados")
@RequiredArgsConstructor
public class SimuladoController {

    private final SimuladoService simuladoService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SimuladoResponseDTO criar(@Valid @RequestBody SimuladoRequestDTO dto) {
        autorizacao.exigirDono(dto.usuarioId());
        Simulado simulado = simuladoService.criar(dto.usuarioId(), dto.nome(), dto.tempoLimiteMinutos());
        return SimuladoResponseDTO.fromEntity(simulado);
    }

    @GetMapping("/{id}")
    public SimuladoResponseDTO buscarPorId(@PathVariable Integer id) {
        Simulado simulado = simuladoService.buscarPorId(id);
        autorizacao.exigirDono(simulado.getUsuario().getId());
        return SimuladoResponseDTO.fromEntity(simulado);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<SimuladoResponseDTO> listarPorUsuario(@PathVariable Integer usuarioId) {
        autorizacao.exigirDono(usuarioId);
        return simuladoService.listarPorUsuario(usuarioId).stream()
                .map(SimuladoResponseDTO::fromEntity)
                .toList();
    }

    @PutMapping("/{id}")
    public SimuladoResponseDTO atualizar(@PathVariable Integer id, @Valid @RequestBody SimuladoRequestDTO dto) {
        autorizacao.exigirDono(simuladoService.buscarPorId(id).getUsuario().getId());
        Simulado simulado = simuladoService.atualizar(id, dto.nome(), dto.tempoLimiteMinutos());
        return SimuladoResponseDTO.fromEntity(simulado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(simuladoService.buscarPorId(id).getUsuario().getId());
        simuladoService.deletar(id);
    }
}
