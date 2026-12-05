package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.Disciplina;
import br.edu.upe.passa.entity.Topico;
import br.edu.upe.passa.entity.dto.TopicoRequestDTO;
import br.edu.upe.passa.repository.DisciplinaRepository;
import br.edu.upe.passa.repository.TopicoRepository;
import br.edu.upe.passa.service.TopicoService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicoServiceImpl implements TopicoService {

    private final DisciplinaRepository disciplinaRepository;
    private final TopicoRepository topicoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Topico> listarTodos() {
        return topicoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Topico buscarPorId(Integer id) {
        return topicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tópico não encontrado"
                ));
    }

    @Override
    @Transactional
    public Topico salvar(TopicoRequestDTO dto) {

        Disciplina disciplina = disciplinaRepository.findById(dto.disciplinaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Disciplina não encontrada"
                ));

        Topico topico = new Topico();
        topico.setNome(dto.nome());
        topico.setDisciplina(disciplina);

        return topicoRepository.save(topico);
    }

    @Override
    @Transactional
    public Topico atualizar(Integer id, TopicoRequestDTO dto) {

        Topico existente = buscarPorId(id);

        Disciplina disciplina = disciplinaRepository.findById(dto.disciplinaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Disciplina não encontrada"
                ));

        existente.setNome(dto.nome());
        existente.setDisciplina(disciplina);

        return topicoRepository.save(existente);
    }

    @Override
    @Transactional
    public void excluir(Integer id) {
        Topico topico = buscarPorId(id);
        topicoRepository.delete(topico);
    }
}