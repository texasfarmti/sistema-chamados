package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.service.AnaliseDadosService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpSession;

import java.util.List;

@Controller
@RequestMapping("/analise-dados")
@RequiredArgsConstructor
public class AnaliseDadosController {

    private final AnaliseDadosService analiseDadosService;

    @GetMapping
    public String index() {
        return "analise-dados";
    }

    @PostMapping("/comparar")
    public String comparar(
        @RequestParam("arquivoA") MultipartFile arquivoA,
        @RequestParam("arquivoB") MultipartFile arquivoB,
        @RequestParam("colunaChave") String colunaChave,
        Model model,
        HttpSession session
    ){

        List<String> resultado = analiseDadosService.comparar(
                arquivoA,
                arquivoB,
                colunaChave
        );

        model.addAttribute("resultado", resultado);
        session.setAttribute("resultadoAnalise", resultado);

        return "analise-dados-resultado";
    }

    @PostMapping("/exportar")
    public ResponseEntity<byte[]> exportarExcel(
            HttpSession session
    ) {

        try {

            List<String> resultado =
                    (List<String>) session.getAttribute("resultadoAnalise");

            if (resultado == null) {

                return ResponseEntity.badRequest().build();
            }

            byte[] excel = analiseDadosService.gerarExcel(resultado);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=resultado-analise.xlsx"
                    )
                    .contentType(
                            MediaType.APPLICATION_OCTET_STREAM
                    )
                    .body(excel);

        } catch (Exception e) {

            return ResponseEntity.internalServerError().build();
        }
    }

}