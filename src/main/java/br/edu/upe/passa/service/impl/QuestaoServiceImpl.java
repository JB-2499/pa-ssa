package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.Prova;
import br.edu.upe.passa.entity.Questao;
import br.edu.upe.passa.entity.Alternativa;
import br.edu.upe.passa.entity.Topico;
import br.edu.upe.passa.repository.ProvaRepository;
import br.edu.upe.passa.repository.QuestaoRepository;
import br.edu.upe.passa.repository.TopicoRepository;
import br.edu.upe.passa.service.QuestaoService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    public Questao salvar(Questao questao) {

        if (questao.getProva() == null || questao.getTopico() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A questão precisa possuir uma prova e um tópico"
            );
        }

        if (questao.getAlternativas() == null ||
                questao.getAlternativas().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A questão precisa possuir alternativas"
            );
        }

        validarLetrasUnicas(questao.getAlternativas());
        questao.setProva(buscarProva(questao.getProva().getId()));
        questao.setTopico(buscarTopico(questao.getTopico().getId()));

        for (Alternativa alternativa : questao.getAlternativas()) {
            alternativa.setQuestao(questao);
        }

        return questaoRepository.save(questao);
    }

    @Override
    @Transactional
    public Questao atualizar(Integer id, Questao questao) {

        Questao existente = buscarPorId(id);
        validarLetrasUnicas(questao.getAlternativas());

        existente.setNumero(questao.getNumero());
        existente.setEnunciado(questao.getEnunciado());
        existente.setLetraCorreta(questao.getLetraCorreta());
        existente.setImagemUrl(questao.getImagemUrl());
        existente.setProva(buscarProva(questao.getProva().getId()));
        existente.setTopico(buscarTopico(questao.getTopico().getId()));

        atualizarAlternativas(existente, questao.getAlternativas());

        return questaoRepository.save(existente);
    }

    @Override
    @Transactional
    public void excluir(Integer id) {
        Questao questao = buscarPorId(id);
        questaoRepository.delete(questao);
    }

    private void atualizarAlternativas(Questao existente, List<Alternativa> novas) {
        Map<String, Alternativa> porLetra = existente.getAlternativas().stream()
                .collect(Collectors.toMap(Alternativa::getLetra, a -> a));

        List<String> letrasRecebidas = novas.stream()
                .map(Alternativa::getLetra)
                .toList();
        existente.getAlternativas().removeIf(a -> !letrasRecebidas.contains(a.getLetra()));

        for (Alternativa nova : novas) {
            Alternativa atual = porLetra.get(nova.getLetra());
            if (atual != null) {
                atual.setTexto(nova.getTexto());
            } else {
                nova.setQuestao(existente);
                existente.getAlternativas().add(nova);
            }
        }
    }

    private void validarLetrasUnicas(List<Alternativa> alternativas) {
        Set<String> letras = new HashSet<>();
        for (Alternativa alternativa : alternativas) {
            if (!letras.add(alternativa.getLetra())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Alternativas com letras repetidas: " + alternativa.getLetra()
                );
            }
        }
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