
package br.edu.upe.passa.service;

import br.edu.upe.passa.entity.Questao;
import br.edu.upe.passa.entity.dto.QuestaoRequestDTO;

import java.util.List;

public interface QuestaoService {

    List<Questao> listarTodas();

    Questao buscarPorId(Integer id);

    Questao salvar(QuestaoRequestDTO dto);

    Questao atualizar(Integer id, QuestaoRequestDTO dto);

    void excluir(Integer id);
}