package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.model.Empresa;
import com.bitrx.sistemachamados.model.HistoricoUsuario;
import com.bitrx.sistemachamados.model.Permissao;
import com.bitrx.sistemachamados.repository.HistoricoUsuarioRepository;
import com.bitrx.sistemachamados.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import java.util.Map;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private HistoricoUsuarioRepository historicoRepository;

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
        model.addAttribute("permissoes",Permissao.values());
        return "form-usuario";
    }

    @PostMapping
    public String salvarUsuario(@ModelAttribute Usuario usuario,
                            Authentication authentication) {

    String username = authentication.getName();

    Usuario usuarioLogado = usuarioRepository
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    if (usuario.getId() != null) {

        Usuario existente = usuarioRepository.findById(usuario.getId())
                .orElseThrow();

        if (!Objects.equals(existente.getUsername(), usuario.getUsername())) {
            salvarHistorico(existente,
                    "Username alterado de '" + existente.getUsername() +
                    "' para '" + usuario.getUsername() + "'",
                    usuarioLogado);
        }

        if (!Objects.equals(existente.getEmpresa(), usuario.getEmpresa())) {
            salvarHistorico(existente,
                    "Empresa alterada de '" + existente.getEmpresa() +
                    "' para '" + usuario.getEmpresa() + "'",
                    usuarioLogado);
        }

        if (!Objects.equals(existente.getModulos(), usuario.getModulos())) {
            salvarHistorico(existente,
            "Módulos alterados de '" + existente.getModulos() +
            "' para '" + usuario.getModulos() + "'",
            usuarioLogado);
        }

        if (!Objects.equals(existente.getRoles(), usuario.getRoles())) {
            salvarHistorico(existente,
                    "Roles alteradas de '" + existente.getRoles() +
                    "' para '" + usuario.getRoles() + "'",
                    usuarioLogado);
        }

        if (!Objects.equals(
                existente.getPermissoes(), usuario.getPermissoes())) {
            salvarHistorico(
                existente,
                "Permissões alteradas de '" +
                existente.getPermissoes() +
                "' para '" +
                usuario.getPermissoes() + "'",
                usuarioLogado
            );
        }

        if (usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
            existente.setPassword(passwordEncoder.encode(usuario.getPassword()));
            salvarHistorico(existente, "Senha alterada", usuarioLogado);
        }

        existente.setUsername(usuario.getUsername());
        existente.setEmpresa(usuario.getEmpresa());
        existente.setRoles(usuario.getRoles());
        existente.setModulos(usuario.getModulos());
        existente.setPermissoes(usuario.getPermissoes());

        usuarioRepository.save(existente);

    } else {

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setTwoFactorEnabled(true);
        usuarioRepository.save(usuario);
    }

    return "redirect:/usuarios";
    }

    @GetMapping
    public String listarUsuarios(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String search,
                             Model model) {

    Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

    Page<Usuario> pagina;

    if (search != null && !search.isEmpty()) {
        pagina = usuarioRepository.findByUsernameContainingIgnoreCase(search, pageable);
    } else {
        pagina = usuarioRepository.findAll(pageable);
    }

    Map<Long, Boolean> mapaHistorico = new HashMap<>();

    for (Usuario u : pagina.getContent()) {
        boolean temHistorico = historicoRepository.existsByUsuarioId(u.getId());
        mapaHistorico.put(u.getId(), temHistorico);
    }

    model.addAttribute("mapaHistorico", mapaHistorico);


    model.addAttribute("usuarios", pagina.getContent());
    model.addAttribute("paginaAtual", page);
    model.addAttribute("totalPaginas", pagina.getTotalPages());
    model.addAttribute("totalItens", pagina.getTotalElements());
    model.addAttribute("search", search);

    return "lista-usuarios";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
    model.addAttribute("permissoes",Permissao.values());

    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    model.addAttribute("usuario", usuario);
    model.addAttribute("empresas", Empresa.values());

    return "form-usuario";
    }

    @GetMapping("/historico/{id}")
    public String verHistorico(@PathVariable Long id, Model model) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow();

        model.addAttribute("usuario", usuario);

        model.addAttribute("historicos",
                historicoRepository.findByUsuarioIdOrderByDataAlteracaoDesc(id));

        return "historico-usuario";
    }

    private void salvarHistorico(Usuario usuario, String descricao, Usuario responsavel) {

    HistoricoUsuario h = new HistoricoUsuario();
    h.setUsuario(usuario);
    h.setDescricao(descricao);
    h.setDataAlteracao(LocalDateTime.now());
    h.setResponsavel(responsavel);

    historicoRepository.save(h);
    }
}