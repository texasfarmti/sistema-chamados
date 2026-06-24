package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.TipoAtendimento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoAtendimentoRepository extends JpaRepository<TipoAtendimento, Long> {
}