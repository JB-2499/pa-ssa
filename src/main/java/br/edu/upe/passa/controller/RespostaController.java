package br.edu.upe.passa.controller;

import br.edu.upe.passa.entity.dto.RespostaRequestDTO;
import br.edu.upe.passa.entity.dto.RespostaResponseDTO;
import br.edu.upe.passa.entity.Resposta;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.RespostaService;
import br.edu.upe.passa.service.TentativaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/respostas")
@RequiredArgsConstructor
public class RespostaController {

    private final RespostaService respostaService;
    private final TentativaService tentativaService;
    private final AutorizacaoService autorizacao;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaResponseDTO registrar(@Valid @RequestBody RespostaRequestDTO dto) {
        autorizacao.exigirDono(dto.usuarioId());
        Resposta resposta = respostaService.registrar(
                dto.usuarioId(), dto.questaoId(), dto.letraMarcada(), dto.tentativaId());
        return RespostaResponseDTO.fromEntity(resposta);
    }

    @GetMapping("/{id}")
    public RespostaResponseDTO buscarPorId(@PathVariable Integer id) {
        Resposta resposta = respostaService.buscarPorId(id);
        autorizacao.exigirDono(resposta.getUsuario().getId());
        return RespostaResponseDTO.fromEntity(resposta);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<RespostaResponseDTO> listarPorUsuario(@PathVariable Integer usuarioId) {
        autorizacao.exigirDono(usuarioId);
        return respostaService.listarPorUsuario(usuarioId).stream()
                .map(RespostaResponseDTO::fromEntity)
                .toList();
    }

    @GetMapping("/tentativa/{tentativaId}")
    public List<RespostaResponseDTO> listarPorTentativa(@PathVariable Integer tentativaId) {
        autorizacao.exigirDono(tentativaService.buscarPorId(tentativaId).getUsuario().getId());
        return respostaService.listarPorTentativa(tentativaId).stream()
                .map(RespostaResponseDTO::fromEntity)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        autorizacao.exigirDono(respostaService.buscarPorId(id).getUsuario().getId());
        respostaService.deletar(id);
    }
}