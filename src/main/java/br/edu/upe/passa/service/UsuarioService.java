package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.UsuarioPerfilRequestDTO;
import br.edu.upe.passa.entity.dto.UsuarioRequestDTO;

import java.util.List;

public interface UsuarioService {

    Usuario criar(UsuarioRequestDTO dto);

    Usuario buscarPorId(Integer id);

    List<Usuario> listarTodos();

    Usuario atualizar(Integer id, UsuarioPerfilRequestDTO dto);

    Usuario confirmarEmail(String codigo);

    Usuario redefinirSenha(String codigo, String novaSenha);

    Usuario trocarEmail(String codigo);

    void deletar(Integer id);
}