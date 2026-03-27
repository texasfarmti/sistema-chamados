package com.bitrx.sistemachamados.repository;

import com.bitrx.sistemachamados.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);
    

    List<Usuario> findByRolesContaining(String role);
}