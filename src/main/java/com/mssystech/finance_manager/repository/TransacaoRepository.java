
package com.mssystech.finance_manager.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mssystech.finance_manager.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    // Listar todas as transações de um utilizador por ordem cronológica.
    // Em datas iguais, o ID crescente respeita a sequência de criação.
    @Query("""
        SELECT t FROM Transacao t
        WHERE t.usuario.id = :usuarioId
        ORDER BY t.data ASC, t.id ASC
    """)
    List<Transacao> findByUsuarioId(
            @Param("usuarioId") Long usuarioId
    );

    // Procurar uma transação pelo ID e pelo utilizador.
    Optional<Transacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    // Somar receitas ou despesas de um utilizador.
    @Query("""
        SELECT COALESCE(SUM(t.valor), 0)
        FROM Transacao t
        WHERE t.usuario.id = :usuarioId
        AND UPPER(t.tipo) = :tipo
    """)
    BigDecimal somarPorUsuarioETipo(
            @Param("usuarioId") Long usuarioId,
            @Param("tipo") String tipo
    );

    // Contar o número de transações de um utilizador.
    long countByUsuarioId(Long usuarioId);

    // Filtrar transações mantendo a mesma ordenação cronológica.
    @Query("""
        SELECT t FROM Transacao t
        WHERE t.usuario.id = :usuarioId
        AND (:tipo IS NULL OR UPPER(t.tipo) = UPPER(:tipo))
        AND (:categoria IS NULL OR LOWER(t.categoria) = LOWER(:categoria))
        AND (:dataInicial IS NULL OR t.data >= :dataInicial)
        AND (:dataFinal IS NULL OR t.data <= :dataFinal)
        ORDER BY t.data ASC, t.id ASC
    """)
    List<Transacao> filtrarPorUsuario(
            @Param("usuarioId") Long usuarioId,
            @Param("tipo") String tipo,
            @Param("categoria") String categoria,
            @Param("dataInicial") LocalDate dataInicial,
            @Param("dataFinal") LocalDate dataFinal
    );
}
