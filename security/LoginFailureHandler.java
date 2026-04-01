package com.bitrx.sistemachamados.security;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private static final int MAX_TENTATIVAS = 3;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                    HttpServletResponse response,
                                    AuthenticationException exception)
        throws IOException, ServletException {

    String username = request.getParameter("username");

    Optional<Usuario> optional = usuarioRepository.findByUsername(username);

    if (optional.isPresent()) {
        Usuario usuario = optional.get();

        if (usuario.isBloqueado()) {
            response.sendRedirect("/login?bloqueado");
            return;
        }

        int tentativas = usuario.getTentativasFalha() + 1;
        usuario.setTentativasFalha(tentativas);

        if (tentativas >= MAX_TENTATIVAS) {
            usuario.setBloqueado(true);
            usuarioRepository.save(usuario);

            // 🔥 BLOQUEOU AGORA
            response.sendRedirect("/login?bloqueado");
            return;
        }

        usuarioRepository.save(usuario);
    }

    response.sendRedirect("/login?erro");
    }
}