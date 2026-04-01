package com.bitrx.sistemachamados.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;

import java.io.IOException;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

@Autowired
private UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String username = authentication.getName();

        Usuario usuario = usuarioRepository.findByUsername(username).get();
        usuario.setTentativasFalha(0);
        usuarioRepository.save(usuario);

        boolean ecommerce = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_ECOMMERCE"));

        boolean chamados = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_CHAMADOS"));

        if (ecommerce && chamados) {
            response.sendRedirect("/selecionar-modulo");
        } else if (ecommerce) {
            response.sendRedirect("/ecommerce");
        } else if (chamados) {
            response.sendRedirect("/chamados");
        } else {
            response.sendRedirect("/login?semacesso");
        }
    }
}