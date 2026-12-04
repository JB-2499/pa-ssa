package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Disciplina;
import br.edu.upe.passa.entity.dto.DisciplinaRequestDTO;

import java.util.List;

public interface DisciplinaService {

    List<Disciplina> listarTodas();

    Disciplina buscarPorId(Integer id);

    Disciplina salvar(DisciplinaRequestDTO dto);

    Disciplina atualizar(Integer id, DisciplinaRequestDTO dto);

    void excluir(Integer id);
}