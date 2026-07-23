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
import com.bitrx.sistemachamados.service.TwoFactorService;

import java.io.IOException;
import java.time.LocalDate;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

@Autowired
private UsuarioRepository usuarioRepository;

@Autowired
private RateLimitService rateLimitService;

@Autowired
private TwoFactorService twoFactorService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String ip = getClientIP(request);
        rateLimitService.reset(ip);

        String username = authentication.getName();

        Usuario usuario = usuarioRepository.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuario.setTentativasFalha(0);
        usuario.setBloqueado(false);
        usuarioRepository.save(usuario);

        if (usuario.getSecret2FA() == null) {

            String secret = twoFactorService.gerarSecret();
            usuario.setSecret2FA(secret);
            usuarioRepository.save(usuario);

            request.getSession().setAttribute("2fa_user", usuario.getId());

            response.sendRedirect("/2fa/setup");
            return;
        }

        LocalDate hoje = LocalDate.now();

        if (usuario.getUltimo2FAVerificado() == null ||
            !usuario.getUltimo2FAVerificado().toLocalDate().equals(hoje)) {

            request.getSession().setAttribute("2fa_user", usuario.getId());
            response.sendRedirect("/2fa/validar");
            return;
        }

        boolean ecommerce = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_ECOMMERCE"));

        boolean chamados = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_CHAMADOS"));

        boolean analiseDados = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_ANALISE_DADOS"));

        boolean separacao = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_SEPARACAO"));

        boolean embalamento = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODULO_EMBALAMENTO"));

        int quantidadeModulos = 0;

        if (ecommerce) quantidadeModulos++;
        if (chamados) quantidadeModulos++;
        if (analiseDados) quantidadeModulos++;
        if (separacao) quantidadeModulos++;
        if (embalamento) quantidadeModulos++;

        if (quantidadeModulos > 1) {

            response.sendRedirect("/selecionar-modulo");

        } else if (ecommerce) {

            response.sendRedirect("/ecommerce");

        } else if (chamados) {

            response.sendRedirect("/chamados");

        } else if (analiseDados) {

            response.sendRedirect("/analise-dados");

        } else if (separacao) {

            response.sendRedirect("/separacao");

        } else if (embalamento) {

            response.sendRedirect("/embalamento-pedido");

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