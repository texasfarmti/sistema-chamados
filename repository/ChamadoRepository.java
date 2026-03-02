package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Chamado;
import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.model.TipoSolicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    Page<Chamado> findByUsuario(Usuario usuario, Pageable pageable);

    Page<Chamado> findByTipoSolicitacao(TipoSolicitacao tipoSolicitacao,
                                        Pageable pageable);

    Page<Chamado> findByUsuarioAndTipoSolicitacao(Usuario usuario,
                                                  TipoSolicitacao tipo,
                                                  Pageable pageable);
}

