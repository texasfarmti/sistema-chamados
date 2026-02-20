package com.bitrx.sistemachamados.controller;

import org.springframework.security.core.Authentication;
import com.bitrx.sistemachamados.model.Chamado;
import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.ChamadoRepository;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoController(ChamadoRepository repository,
                             UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTAR TODOS
    @GetMapping
    public String listar(Model model, Authentication authentication) {

        String username = authentication.getName();

        Usuario usuarioLogado = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("chamados", repository.findAll());
        } else {
            model.addAttribute("chamados", repository.findByUsuario(usuarioLogado));
        }

        return "lista-chamados";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("chamado", new Chamado());
        return "form-chamado";
    }

    @PostMapping
    public String salvar(@ModelAttribute Chamado chamadoForm,
                         Authentication authentication) {

        Chamado chamado;

        if (chamadoForm.getId() != null) {

            chamado = repository.findById(chamadoForm.getId())
                    .orElseThrow(() -> new RuntimeException("Chamado não encontrado"));

            chamado.setTitulo(chamadoForm.getTitulo());
            chamado.setDescricao(chamadoForm.getDescricao());
            chamado.setStatus(chamadoForm.getStatus());
            chamado.setPrioridade(chamadoForm.getPrioridade());

            if ("FINALIZADO".equals(chamadoForm.getStatus()) &&
                    chamado.getDataFinalizacao() == null) {

                chamado.setDataFinalizacao(LocalDateTime.now());
            }

        } else {

            String username = authentication.getName();

            Usuario usuarioLogado = usuarioRepository
                    .findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

            chamado = chamadoForm;
            chamado.setUsuario(usuarioLogado);
            chamado.setDataAbertura(LocalDateTime.now());
        }

        repository.save(chamado);

        return "redirect:/chamados";
    }

    @GetMapping("/editar/{id}")
    public String editarChamado(@PathVariable Long id, Model model) {
        Chamado chamado = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("chamado", chamado);
        return "editar-chamado";
    }
}