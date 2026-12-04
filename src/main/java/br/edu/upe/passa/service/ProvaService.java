package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Prova;
import br.edu.upe.passa.entity.dto.ProvaRequestDTO;

import java.util.List;

public interface ProvaService {

    List<Prova> listarTodas();

    Prova buscarPorId(Integer id);

    Prova salvar(ProvaRequestDTO dto);

    void excluir(Integer id);
}