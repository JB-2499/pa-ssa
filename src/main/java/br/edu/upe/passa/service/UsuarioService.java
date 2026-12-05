package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.UsuarioRequestDTO;

import java.util.List;

public interface UsuarioService {

    Usuario criar(UsuarioRequestDTO dto);

    Usuario buscarPorId(Integer id);

    List<Usuario> listarTodos();

    Usuario atualizar(Integer id, UsuarioRequestDTO dto);

    void deletar(Integer id);
}