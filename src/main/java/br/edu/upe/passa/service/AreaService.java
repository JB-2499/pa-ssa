package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Area;
import br.edu.upe.passa.entity.dto.AreaRequestDTO;

import java.util.List;

public interface AreaService {

    List<Area> listarTodas();

    Area buscarPorId(Integer id);

    Area salvar(AreaRequestDTO dto);

    Area atualizar(Integer id, AreaRequestDTO dto);

    void excluir(Integer id);
}