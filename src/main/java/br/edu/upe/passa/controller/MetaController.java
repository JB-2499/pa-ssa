package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.MetaRequestDTO;
import br.edu.upe.passa.entity.dto.MetaResponseDTO;
import br.edu.upe.passa.entity.Meta;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.MetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metas")
@RequiredArgsConstructor
public class MetaController {

    private final MetaService metaService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MetaResponseDTO criar(@Valid @RequestBody MetaRequestDTO dto) {
        autorizacao.exigirDono(dto.usuarioId());
        Meta meta = metaService.criar(dto.usuarioId(), dto.areaId(), dto.taxaDesejada(), dto.dataAlvo());
        return MetaResponseDTO.fromEntity(meta);
    }

    @GetMapping("/{id}")
    public MetaResponseDTO buscarPorId(@PathVariable Integer id) {
        Meta meta = metaService.buscarPorId(id);
        autorizacao.exigirDono(meta.getUsuario().getId());
        return MetaResponseDTO.fromEntity(meta);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<MetaResponseDTO> listarPorUsuario(@PathVariable Integer usuarioId) {
        autorizacao.exigirDono(usuarioId);
        return metaService.listarPorUsuario(usuarioId).stream()
                .map(MetaResponseDTO::fromEntity)
                .toList();
    }

    @PutMapping("/{id}")
    public MetaResponseDTO atualizar(@PathVariable Integer id, @Valid @RequestBody MetaRequestDTO dto) {
        autorizacao.exigirDono(metaService.buscarPorId(id).getUsuario().getId());
        Meta meta = metaService.atualizar(id, dto.taxaDesejada(), dto.dataAlvo());
        return MetaResponseDTO.fromEntity(meta);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(metaService.buscarPorId(id).getUsuario().getId());
        metaService.deletar(id);
    }
}