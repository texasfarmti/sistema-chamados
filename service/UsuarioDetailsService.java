package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.security.core.GrantedAuthority;
import java.util.*;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

    Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

    List<GrantedAuthority> authorities = new ArrayList<>();

    if (usuario.getRoles() != null) {
        usuario.getRoles().forEach(role ->
                authorities.add(new SimpleGrantedAuthority(role))
        );
    }

    if (usuario.getModulos() != null) {
        usuario.getModulos().forEach(modulo ->
                authorities.add(new SimpleGrantedAuthority("MODULO_" + modulo.name()))
        );
    }

    if (usuario.getPermissoes() != null) {

        usuario.getPermissoes().forEach(permissao ->

                authorities.add(
                new SimpleGrantedAuthority(
                        "PERMISSAO_" + permissao.name()
                )
                )
        );
        }

    return User.builder()
            .username(usuario.getUsername())
            .password(usuario.getPassword())
            .authorities(authorities)
            .accountLocked(usuario.isBloqueado())
            .build();
    }
}