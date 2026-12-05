package br.edu.upe.passa.repository;

import br.edu.upe.passa.entity.TokenVerificacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TokenVerificacaoRepository extends JpaRepository<TokenVerificacao, Integer> {

    Optional<TokenVerificacao> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<TokenVerificacao> findByUsuarioId(Integer usuarioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TokenVerificacao t WHERE t.codigo = :codigo")
    Optional<TokenVerificacao> findByCodigoParaAtualizacao(
            @Param("codigo") String codigo
    );
}