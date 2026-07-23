package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Embalador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmbaladorRepository
        extends JpaRepository<Embalador, Long> {

    List<Embalador> findByAtivoTrueOrderByNomeAsc();

}