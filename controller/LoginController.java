package com.bitrx.sistemachamados.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
    @GetMapping("/selecionar-modulo")
    public String selecionarModulo() {
        return "selecionar-modulo";
    }
}