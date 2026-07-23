package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.EmbalamentoPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EmbalamentoPedidoRepository
        extends JpaRepository<EmbalamentoPedido, Long> {

    List<EmbalamentoPedido> findByDataInicioBetween(
            LocalDateTime inicio,
            LocalDateTime fim
    );
}