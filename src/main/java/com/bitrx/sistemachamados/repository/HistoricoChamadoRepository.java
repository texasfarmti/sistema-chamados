package com.bitrx.sistemachamados.repository;

import java.util.List;
import com.bitrx.sistemachamados.model.HistoricoChamado;
import org.springframework.data.jpa.repository.JpaRepository;


public interface HistoricoChamadoRepository
        extends JpaRepository<HistoricoChamado, Long> {
    boolean existsByChamadoId(Long chamadoId);

    List<HistoricoChamado> findByChamadoIdOrderByDataAlteracaoDesc(Long chamadoId);
}