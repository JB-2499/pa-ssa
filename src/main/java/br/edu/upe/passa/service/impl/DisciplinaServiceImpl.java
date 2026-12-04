package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.Area;
import br.edu.upe.passa.entity.Disciplina;
import br.edu.upe.passa.entity.dto.DisciplinaRequestDTO;
import br.edu.upe.passa.repository.AreaRepository;
import br.edu.upe.passa.repository.DisciplinaRepository;
import br.edu.upe.passa.service.DisciplinaService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisciplinaServiceImpl implements DisciplinaService {

    private final AreaRepository areaRepository;
    private final DisciplinaRepository disciplinaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Disciplina> listarTodas() {
        return disciplinaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Disciplina buscarPorId(Integer id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Disciplina não encontrada"
                ));
    }

    @Override
    @Transactional
    public Disciplina salvar(DisciplinaRequestDTO dto) {

        Area area = areaRepository.findById(dto.areaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Área não encontrada"
                ));

        Disciplina disciplina = new Disciplina();
        disciplina.setNome(dto.nome());
        disciplina.setArea(area);

        return disciplinaRepository.save(disciplina);
    }

    @Override
    @Transactional
    public Disciplina atualizar(Integer id, DisciplinaRequestDTO dto) {

        Disciplina existente = buscarPorId(id);

        Area area = areaRepository.findById(dto.areaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Área não encontrada"
                ));

        existente.setNome(dto.nome());
        existente.setArea(area);

        return disciplinaRepository.save(existente);
    }

    @Override
    @Transactional
    public void excluir(Integer id) {
        Disciplina disciplina = buscarPorId(id);
        disciplinaRepository.delete(disciplina);
    }
}