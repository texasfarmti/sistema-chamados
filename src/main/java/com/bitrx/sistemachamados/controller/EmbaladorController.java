package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.service.EmbaladorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/embaladores")
@RequiredArgsConstructor
public class EmbaladorController {

    private final EmbaladorService service;

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("embaladores", service.listarTodos());
        return "embaladores";
    }

    @PostMapping("/{id}/status")
    public String alterarStatus(
            @PathVariable Long id,
            @RequestParam boolean ativo,
            RedirectAttributes redirectAttributes
    ) {

        try {
            service.alterarStatus(id, ativo);
            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Status do embalador atualizado com sucesso."
            );
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    exception.getMessage()
            );
        }

        return "redirect:/embaladores";
    }
}
