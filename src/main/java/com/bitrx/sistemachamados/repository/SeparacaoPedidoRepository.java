package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.SeparacaoPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SeparacaoPedidoRepository
        extends JpaRepository<SeparacaoPedido, Long> {

    List<SeparacaoPedido> findByDataInicioBetween(
            LocalDateTime inicio,
            LocalDateTime fim
    );
}