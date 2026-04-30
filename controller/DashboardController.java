package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public String dashboard(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fim,
            Model model
    ){

        LocalDateTime dataInicio = inicio == null ?
                LocalDate.now().minusMonths(1).atStartOfDay() :
                LocalDate.parse(inicio).atStartOfDay();

        LocalDateTime dataFim = fim == null ?
                LocalDateTime.now() :
                LocalDate.parse(fim).atTime(23,59);

        model.addAttribute("linha", service.chamadosPorDia(dataInicio,dataFim));
        model.addAttribute("pizzaAtendimento", service.tipoAtendimento(dataInicio,dataFim));
        model.addAttribute("pizzaSolicitacao", service.tipoSolicitacao(dataInicio,dataFim));

        return "dashboard";
    }
}