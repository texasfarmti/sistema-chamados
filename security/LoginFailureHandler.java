package com.bitrx.sistemachamados.security;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;

import io.github.bucket4j.Bucket;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import com.bitrx.sistemachamados.security.RateLimitService;

import java.io.IOException;
import java.util.Optional;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RateLimitService rateLimitService;

    private static final int MAX_TENTATIVAS = 3;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                HttpServletResponse response,
                                AuthenticationException exception)
    throws IOException, ServletException {

    String ip = getClientIP(request);
    Bucket bucket = rateLimitService.resolveBucket(ip);

    if (!bucket.tryConsume(1)) {
        System.out.println("IP BLOQUEADO: " + ip);
        response.sendRedirect("/login?rateLimit");
        return;
    }

    String username = request.getParameter("username");

    Optional<Usuario> optional = usuarioRepository.findByUsername(username);

    if (optional.isEmpty()) {
        System.out.println("Usuário não encontrado: " + username);
        response.sendRedirect("/login?erro");
        return;
    }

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

        response.sendRedirect("/login?bloqueado");
        return;
    }

    usuarioRepository.save(usuario);

    response.sendRedirect("/login?erro");
    }

    private String getClientIP(HttpServletRequest request) {
    String xfHeader = request.getHeader("X-Forwarded-For");

    if (xfHeader == null || xfHeader.isEmpty()) {
        return request.getRemoteAddr();
    }

    return xfHeader.split(",")[0].trim();
    }
}