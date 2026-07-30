package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Embalador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmbaladorRepository
        extends JpaRepository<Embalador, Long> {

    List<Embalador> findByAtivoTrueOrderByNomeAsc();

    List<Embalador> findAllByOrderByNomeAsc();

    Optional<Embalador> findByNomeIgnoreCase(String nome);

}
