package com.bitrx.sistemachamados.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VideoPageController {

    @GetMapping("/video/novo")
    public String formVideo() {
        return "form-video";
    }

    @GetMapping("/videos/lista")
    public String listaVideos() {
        return "lista-videos"; 
    }
    @GetMapping("/ecommerce")
    public String homeEcommerce() {
        return "ecommerce-home";
    }
}