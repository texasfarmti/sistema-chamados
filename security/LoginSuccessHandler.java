package com.bitrx.sistemachamados.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import com.bitrx.sistemachamados.security.RateLimitService;

import java.io.IOException;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

@Autowired
private UsuarioRepository usuarioRepository;

@Autowired
private RateLimitService rateLimitService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String ip = getClientIP(request);
        rateLimitService.reset(ip);

        String username = authentication.getName();

        usuarioRepository.findByUsername(username).ifPresent(usuario -> {
            usuario.setTentativasFalha(0);
            usuario.setBloqueado(false);
            usuarioRepository.save(usuario);
        });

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

    private String getClientIP(HttpServletRequest request) {
    String xfHeader = request.getHeader("X-Forwarded-For");

    if (xfHeader == null || xfHeader.isEmpty()) {
        return request.getRemoteAddr();
    }

    return xfHeader.split(",")[0].trim();
    }
}