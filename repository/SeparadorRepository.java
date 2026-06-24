package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Separador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeparadorRepository
        extends JpaRepository<Separador, Long> {

    List<Separador> findByAtivoTrueOrderByNomeAsc();

}