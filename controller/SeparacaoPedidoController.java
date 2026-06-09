package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.service.SeparacaoPedidoService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.bitrx.sistemachamados.dto.RankingSeparadorDTO;

import java.util.List;

@Controller
@RequestMapping("/separacao")
@RequiredArgsConstructor
public class SeparacaoPedidoController {

    private final SeparacaoPedidoService service;

    @GetMapping
        public String index(
                @RequestParam(required = false) String data,
                Model model
        ) {

        if (data != null && !data.isBlank()) {

                model.addAttribute(
                        "pedidos",
                        service.listarPorData(data)
                );

        } else {

                model.addAttribute(
                        "pedidos",
                        service.listar()
                );
        }

        model.addAttribute(
                "separadores",
                service.listarSeparadores()
        );

        model.addAttribute(
                "dataFiltro",
                data
        );

        return "separacao";
        }

    @PostMapping("/iniciar")
    public String iniciar(
            @RequestParam String cliente,
            @RequestParam List<Long> separadorIds,
            @RequestParam BigDecimal valorPedido
    ) {

        service.iniciar(
                cliente,
                separadorIds,
                valorPedido
        );

        return "redirect:/separacao";
    }

    @PostMapping("/finalizar/{id}")
    public String finalizar(
            @PathVariable Long id
    ) {

        service.finalizar(id);

        return "redirect:/separacao";
    }

    @GetMapping("/editar/{id}")
        public String editar(
                @PathVariable Long id,
                Model model
        ) {

        model.addAttribute(
                "pedido",
                service.buscarPorId(id)
        );

        model.addAttribute(
                "separadores",
                service.listarSeparadores()
        );

        return "separacao-editar";
        }

        @PostMapping("/editar/{id}")
        public String salvarEdicao(
                @PathVariable Long id,
                @RequestParam String cliente,
                @RequestParam BigDecimal valorPedido,
                @RequestParam List<Long> separadorIds
        ) {

        service.atualizarPedido(
                id,
                cliente,
                valorPedido,
                separadorIds
        );

        return "redirect:/separacao";
        }

        @GetMapping("/ranking")
        public String ranking(Model model) {

        model.addAttribute(
                "ranking",
                service.gerarRanking()
        );

        return "separacao-ranking";
        }

        @GetMapping("/ranking/excel")
        public void exportarExcel(
                HttpServletResponse response
        ) throws Exception {

        List<RankingSeparadorDTO> ranking =
                service.gerarRanking();

        Workbook workbook =
                new XSSFWorkbook();

        Sheet sheet =
                workbook.createSheet("Ranking");

        Row header =
                sheet.createRow(0);

        header.createCell(0)
                .setCellValue("Separador");

        header.createCell(1)
                .setCellValue("Pedidos");

        header.createCell(2)
                .setCellValue("Valor Total");

        int linha = 1;

        for (RankingSeparadorDTO r : ranking) {

                Row row =
                        sheet.createRow(linha++);

                row.createCell(0)
                        .setCellValue(r.getNome());

                row.createCell(1)
                        .setCellValue(
                                r.getQuantidadePedidos()
                        );

                row.createCell(2)
                        .setCellValue(
                                r.getValorTotal().doubleValue()
                        );
        }

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=ranking-separadores.xlsx"
        );

        workbook.write(
                response.getOutputStream()
        );

        workbook.close();
        }

        @PostMapping("/pausar/{id}")
        public String pausar(
                @PathVariable Long id
        ) {

                service.pausar(id);

                return "redirect:/separacao";
        }

        @PostMapping("/retomar/{id}")
        public String retomar(
                @PathVariable Long id
        ) {

                service.retomar(id);

                return "redirect:/separacao";
        }
}