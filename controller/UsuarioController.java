package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.model.Empresa;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/novo")
    public String novoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("empresas", Empresa.values());
        return "form-usuario";
    }

    @PostMapping
    public String salvarUsuario(@ModelAttribute Usuario usuario) {

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        usuarioRepository.save(usuario);

        return "redirect:/chamados";
    }

    @GetMapping
    public String listarUsuarios(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

        Page<Usuario> pagina = usuarioRepository.findAll(pageable);

        List<Usuario> usuarios = pagina.getContent();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("paginaAtual", page);
        model.addAttribute("totalPaginas", pagina.getTotalPages());
        model.addAttribute("totalItens", pagina.getTotalElements());

        return "lista-usuarios";
    }
}