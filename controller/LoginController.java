package com.bitrx.sistemachamados.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.transaction.annotation.Transactional;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import com.bitrx.sistemachamados.service.TwoFactorService;
import com.bitrx.sistemachamados.service.UsuarioDetailsService;

import org.springframework.ui.Model;

import jakarta.servlet.http.HttpSession;



@Controller
public class LoginController {

@Autowired
private UsuarioRepository usuarioRepository;

@Autowired
private TwoFactorService twoFactorService;

@Autowired
private UsuarioDetailsService usuarioDetailsService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/selecionar-modulo")
    public String selecionarModulo() {
        return "selecionar-modulo";
    }

    @GetMapping("/2fa/setup")
    public String setup2FA(HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("2fa_user");

        if (userId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioRepository.findById(userId).orElseThrow();

        String qr = twoFactorService.gerarQrCode(
                usuario.getUsername(),
                usuario.getSecret2FA()
        );

        model.addAttribute("qrCode", qr);

        return "2fa-setup";
    }

    @Transactional
    @PostMapping("/2fa/confirm")
    public String confirmar2FA(@RequestParam String codigo, HttpSession session) {

        Long userId = (Long) session.getAttribute("2fa_user");

        if (userId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioRepository.findById(userId).orElseThrow();

        if (twoFactorService.validarCodigo(usuario.getSecret2FA(), codigo)) {
            usuario.setTwoFactorEnabled(true);
            usuario.setUltimo2FAVerificado(LocalDateTime.now());
            usuarioRepository.save(usuario);

            session.removeAttribute("2fa_user");

            return "redirect:/selecionar-modulo";
        }

        return "redirect:/2fa/setup?erro";
    }

    @GetMapping("/2fa/validar")
    public String telaValidar2FA(HttpSession session) {

        Long userId = (Long) session.getAttribute("2fa_user");

        if (userId == null) {
            return "redirect:/login";
        }

        return "2fa-validar";
    }

    @PostMapping("/2fa/validar")
    @Transactional
    public String validar2FA(@RequestParam String codigo, HttpSession session) {

        Long userId = (Long) session.getAttribute("2fa_user");

        if (userId == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioRepository.findById(userId).orElseThrow();

        System.out.println("CÓDIGO RECEBIDO: " + codigo);
        System.out.println("SECRET: " + usuario.getSecret2FA());
        System.out.println("VALIDO? " + twoFactorService.validarCodigo(usuario.getSecret2FA(), codigo));


        if (twoFactorService.validarCodigo(usuario.getSecret2FA(), codigo)) {

            usuario.setUltimo2FAVerificado(LocalDateTime.now());
            usuarioRepository.save(usuario);

            UserDetails userDetails =
                    usuarioDetailsService.loadUserByUsername(usuario.getUsername());

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);

            session.removeAttribute("2fa_user");

            return "redirect:/selecionar-modulo";
        }

        return "redirect:/2fa/validar?erro";
    }
}