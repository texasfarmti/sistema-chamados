package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.AjudanteTemporario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AjudanteTemporarioRepository
        extends JpaRepository<AjudanteTemporario, Long> {

    List<AjudanteTemporario> findAllByOrderByNomeAsc();

    Optional<AjudanteTemporario> findByNomeIgnoreCase(String nome);

    Optional<AjudanteTemporario> findByEmbaladorId(Long embaladorId);
}
