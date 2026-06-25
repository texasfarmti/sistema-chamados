package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Chamado;
import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.model.TipoSolicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bitrx.sistemachamados.dto.ChamadosPorDiaDTO;
import com.bitrx.sistemachamados.dto.DashboardPizzaDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    Page<Chamado> findByUsuario(Usuario usuario, Pageable pageable);

    Page<Chamado> findByTipoSolicitacao(TipoSolicitacao tipoSolicitacao,
                                        Pageable pageable);

    Page<Chamado> findByUsuarioAndTipoSolicitacao(Usuario usuario,
                                                  TipoSolicitacao tipo,
                                                  Pageable pageable);

    @Query("""
    SELECT c FROM Chamado c
    WHERE 
        CAST(c.id AS string) LIKE CONCAT('%', :search, '%')

        OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :search, '%'))

        OR LOWER(c.tipoAtendimento.nome) LIKE LOWER(CONCAT('%', :search, '%'))
    """)
    Page<Chamado> buscarPorDescricaoOuId(@Param("search") String search, Pageable pageable);

    @Query("""
    SELECT c FROM Chamado c
    WHERE c.usuario = :usuario
    AND (
        LOWER(c.descricao) LIKE LOWER(CONCAT('%', :search, '%'))
        OR CAST(c.id AS string) LIKE CONCAT('%', :search, '%')
    )
    """)
    Page<Chamado> buscarPorUsuarioEDescricao(
        @Param("usuario") Usuario usuario,
        @Param("search") String search,
        Pageable pageable
    );

    @Query("""
        SELECT new com.bitrx.sistemachamados.dto.ChamadosPorDiaDTO(
            DATE(c.dataAbertura),
            COUNT(c)
        )
        FROM Chamado c
        WHERE c.dataAbertura BETWEEN :inicio AND :fim
        GROUP BY DATE(c.dataAbertura)
        ORDER BY DATE(c.dataAbertura)
    """)
    List<ChamadosPorDiaDTO> chamadosPorDia(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );


    @Query("""
        SELECT new com.bitrx.sistemachamados.dto.DashboardPizzaDTO(
            ta.nome,
            COUNT(c)
        )
        FROM Chamado c
        JOIN c.tipoAtendimento ta
        WHERE c.dataAbertura BETWEEN :inicio AND :fim
        GROUP BY ta.nome
    """)
    List<DashboardPizzaDTO> chamadosPorTipoAtendimento(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );


    @Query("""
    SELECT new com.bitrx.sistemachamados.dto.DashboardPizzaDTO(
        c.tipoSolicitacao,
        COUNT(c)
    )
    FROM Chamado c
    WHERE c.dataAbertura BETWEEN :inicio AND :fim
    GROUP BY c.tipoSolicitacao
""")
    List<DashboardPizzaDTO> chamadosPorTipoSolicitacao(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}

