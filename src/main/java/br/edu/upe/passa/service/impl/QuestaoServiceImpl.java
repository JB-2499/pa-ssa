
package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.Alternativa;
import br.edu.upe.passa.entity.Prova;
import br.edu.upe.passa.entity.Questao;
import br.edu.upe.passa.entity.Topico;
import br.edu.upe.passa.entity.dto.QuestaoRequestDTO;
import br.edu.upe.passa.repository.ProvaRepository;
import br.edu.upe.passa.repository.QuestaoRepository;
import br.edu.upe.passa.repository.TopicoRepository;
import br.edu.upe.passa.service.QuestaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestaoServiceImpl implements QuestaoService {

    private final ProvaRepository provaRepository;
    private final TopicoRepository topicoRepository;
    private final QuestaoRepository questaoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Questao> listarTodas() {
        return questaoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Questao buscarPorId(Integer id) {
        return questaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Questão não encontrada"
                ));
    }

    @Override
    @Transactional
    public Questao salvar(QuestaoRequestDTO dto) {
        validarAlternativas(dto.alternativas());

        Questao questao = new Questao();

        preencherQuestao(questao, dto);

        List<Alternativa> alternativas = dto.alternativas().stream()
                .map(alternativaDTO -> {
                    Alternativa alternativa = new Alternativa();
                    alternativa.setLetra(normalizarLetra(alternativaDTO.letra()));
                    alternativa.setTexto(alternativaDTO.texto());
                    alternativa.setQuestao(questao);
                    return alternativa;
                })
                .toList();

        questao.setAlternativas(new ArrayList<>(alternativas));

        validarLetraCorreta(questao);

        return questaoRepository.save(questao);
    }

    @Override
    @Transactional
    public Questao atualizar(Integer id, QuestaoRequestDTO dto) {
        validarAlternativas(dto.alternativas());

        Questao existente = buscarPorId(id);

        preencherQuestao(existente, dto);

        Map<String, Alternativa> alternativasExistentes =
                existente.getAlternativas().stream()
                        .collect(Collectors.toMap(
                                alternativa -> normalizarLetra(alternativa.getLetra()),
                                Function.identity()
                        ));

        List<Alternativa> alternativasAtualizadas = new ArrayList<>();

        for (var alternativaDTO : dto.alternativas()) {
            String letra = normalizarLetra(alternativaDTO.letra());

            Alternativa alternativa = alternativasExistentes.get(letra);

            if (alternativa != null) {
                alternativa.setLetra(letra);
                alternativa.setTexto(alternativaDTO.texto());
            } else {
                alternativa = new Alternativa();
                alternativa.setLetra(letra);
                alternativa.setTexto(alternativaDTO.texto());
                alternativa.setQuestao(existente);
            }

            alternativasAtualizadas.add(alternativa);
        }

        existente.getAlternativas().clear();
        existente.getAlternativas().addAll(alternativasAtualizadas);

        validarLetraCorreta(existente);

        return questaoRepository.save(existente);
    }

    @Override
    @Transactional
    public void excluir(Integer id) {
        Questao questao = buscarPorId(id);
        questaoRepository.delete(questao);
    }

    private void preencherQuestao(Questao questao, QuestaoRequestDTO dto) {
        questao.setNumero(dto.numero());
        questao.setEnunciado(dto.enunciado());
        questao.setLetraCorreta(normalizarLetra(dto.letraCorreta()));
        questao.setImagemUrl(dto.imagemUrl());
        questao.setProva(buscarProva(dto.provaId()));
        questao.setTopico(buscarTopico(dto.topicoId()));
    }

    private void validarAlternativas(List<?> alternativas) {
        if (alternativas == null || alternativas.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A questão precisa possuir alternativas"
            );
        }
    }

    private void validarLetrasUnicas(List<Alternativa> alternativas) {
        Set<String> letras = new HashSet<>();

        for (Alternativa alternativa : alternativas) {
            String letra = normalizarLetra(alternativa.getLetra());

            if (!letras.add(letra)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Alternativas com letras repetidas: " + letra
                );
            }
        }
    }

    private void validarLetraCorreta(Questao questao) {
        String letraCorreta = normalizarLetra(questao.getLetraCorreta());

        boolean existe = questao.getAlternativas().stream()
                .anyMatch(alternativa ->
                        normalizarLetra(alternativa.getLetra()).equals(letraCorreta)
                );

        if (!existe) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A letra correta precisa corresponder a uma das alternativas"
            );
        }
    }

    private String normalizarLetra(String letra) {
        return letra == null
                ? ""
                : letra.trim().toUpperCase(Locale.ROOT);
    }

    private Prova buscarProva(Integer id) {
        return provaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prova não encontrada"
                ));
    }

    private Topico buscarTopico(Integer id) {
        return topicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tópico não encontrado"
                ));
    }
}