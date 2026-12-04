package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Topico;
import br.edu.upe.passa.entity.dto.TopicoRequestDTO;

import java.util.List;

public interface TopicoService {

    List<Topico> listarTodos();

    Topico buscarPorId(Integer id);

    Topico salvar(TopicoRequestDTO dto);

    Topico atualizar(Integer id, TopicoRequestDTO dto);

    void excluir(Integer id);
}