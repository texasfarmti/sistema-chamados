package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Representante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepresentanteRepository
        extends JpaRepository<Representante, Long> {

    List<Representante> findByAtivoTrueOrderByNomeAsc();

}
