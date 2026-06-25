package com.bitrx.sistemachamados.repository;
import com.bitrx.sistemachamados.model.HistoricoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoricoUsuarioRepository extends JpaRepository<HistoricoUsuario, Long> {

    List<HistoricoUsuario> findByUsuarioIdOrderByDataAlteracaoDesc(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);

}
