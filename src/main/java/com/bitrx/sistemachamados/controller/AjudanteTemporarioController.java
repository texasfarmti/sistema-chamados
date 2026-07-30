package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.AjudanteTemporario;
import com.bitrx.sistemachamados.service.AjudanteTemporarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ajudantes-temporarios")
@RequiredArgsConstructor
public class AjudanteTemporarioController {

    private final AjudanteTemporarioService service;

    @GetMapping
    public String listar(Model model) {

        prepararTela(model, new AjudanteTemporario());
        return "ajudantes-temporarios";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model
    ) {

        prepararTela(model, service.buscarPorId(id));
        return "ajudantes-temporarios";
    }

    @PostMapping
    public String salvar(
            @RequestParam(required = false) Long id,
            @RequestParam String nome,
            @RequestParam(defaultValue = "false") boolean ativo,
            RedirectAttributes redirectAttributes
    ) {

        try {
            service.salvar(id, nome, ativo);
            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Ajudante temporário salvo com sucesso."
            );
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    exception.getMessage()
            );
        }

        return "redirect:/ajudantes-temporarios";
    }

    private void prepararTela(
            Model model,
            AjudanteTemporario ajudante
    ) {

        model.addAttribute("ajudante", ajudante);
        model.addAttribute("ajudantes", service.listar());
    }
}
