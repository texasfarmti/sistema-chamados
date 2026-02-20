package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Chamado;
import com.bitrx.sistemachamados.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findByUsuario(Usuario usuario);

}

