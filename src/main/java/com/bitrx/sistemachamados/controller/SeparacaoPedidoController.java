package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.dto.RankingSeparadorDTO;
import com.bitrx.sistemachamados.service.SeparacaoPedidoService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/separacao")
@RequiredArgsConstructor
public class SeparacaoPedidoController {

        private static final String PERMISSAO_EDITAR_FINALIZADO =
        "PERMISSAO_EDITAR_SEPARACAO_FINALIZADA";

        private static final String PERMISSAO_EXCLUIR_PEDIDO =
        "PERMISSAO_EXCLUIR_PEDIDO";

        private static final String PERMISSAO_VERIFICA_RANKING =
        "PERMISSAO_VERIFICA_RANKING";

        private static final String PERMISSAO_ALTERAR_PERCENTUAL =
        "PERMISSAO_ALTERAR_PERCENTUAL_SEPARADOR";

    private final SeparacaoPedidoService service;

        @GetMapping
        public String index(
                @RequestParam(required = false) String data,
                @RequestParam(required = false) String cliente,
                @RequestParam(required = false) Long separadorId,
                @RequestParam(required = false, defaultValue = "dataInicio") String ordenarPor,
                Model model,
                Authentication authentication
        ) {

        boolean podeEditarFinalizado = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_EDITAR_FINALIZADO));

        boolean podeExcluirPedido = authentication.getAuthorities()
        .stream()
        .anyMatch(a ->
                a.getAuthority()
                        .equals(PERMISSAO_EXCLUIR_PEDIDO));

        boolean podeVerRanking = authentication.getAuthorities()
        .stream()
        .anyMatch(a ->
                a.getAuthority()
                        .equals(PERMISSAO_VERIFICA_RANKING));

        if (data == null || data.isBlank()) {
        data = LocalDate.now().toString();
        }

        model.addAttribute(
                "pedidos",
                service.listarPorFiltro(
                        data,
                        cliente,
                        separadorId,
                        ordenarPor
                )
        );

        model.addAttribute("dataFiltro", data);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("separadorFiltro", separadorId);
        model.addAttribute("separadores", service.listarSeparadores());
        model.addAttribute("podeEditarFinalizado", podeEditarFinalizado);
        model.addAttribute("podeExcluirPedido", podeExcluirPedido);
        model.addAttribute("podeVerRanking", podeVerRanking);
        model.addAttribute("dataFiltro", data);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("ordenarPor", ordenarPor);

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
                @PathVariable Long id,
                @RequestParam(required = false) String data
        ) {

        service.finalizar(id);

        if (data != null && !data.isBlank()) {
                return "redirect:/separacao?data=" + data;
        }

        return "redirect:/separacao";
        }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            @RequestParam(required = false) String data,
            Model model,
            Authentication authentication
    ) {

        var pedido = service.buscarPorId(id);

        boolean podeEditarFinalizado = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_EDITAR_FINALIZADO));

        boolean podeAlterarPercentuais = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_ALTERAR_PERCENTUAL));

        if ("FINALIZADO".equals(pedido.getStatus())
                && !podeEditarFinalizado) {

            return "redirect:/separacao";
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute(
                "separadores",
                service.listarSeparadores()
        );
        model.addAttribute("dataFiltro", data);
        model.addAttribute(
                "podeAlterarPercentuais",
                podeAlterarPercentuais
        );

        return "separacao-editar";
    }

    @PostMapping("/editar/{id}")
        public String salvarEdicao(
                @PathVariable Long id,
                @RequestParam String cliente,
                @RequestParam BigDecimal valorPedido,
                @RequestParam List<Long> separadorIds,
                @RequestParam(
                        required = false,
                        name = "percentualSeparadorIds"
                )
                List<Long> percentualSeparadorIds,
                @RequestParam(
                        required = false,
                        name = "percentuais"
                )
                List<BigDecimal> percentuais,
                @RequestParam(required = false) String data,
                Authentication authentication
        ) {

        var pedido = service.buscarPorId(id);

        boolean podeEditarFinalizado = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_EDITAR_FINALIZADO));

        boolean podeAlterarPercentuais = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_ALTERAR_PERCENTUAL));

        if ("FINALIZADO".equals(pedido.getStatus())
                && !podeEditarFinalizado) {

            return "redirect:/separacao";
        }

        service.atualizarPedido(
                id,
                cliente,
                valorPedido,
                separadorIds,
                percentualSeparadorIds,
                percentuais,
                podeEditarFinalizado,
                podeAlterarPercentuais
        );

        if (data != null && !data.isBlank()) {
        return "redirect:/separacao?data=" + data;
        }

        return "redirect:/separacao";
    }

    @GetMapping("/ranking")
        public String ranking(
                @RequestParam(required = false) String dataInicio,
                @RequestParam(required = false) String dataFim,
                Model model
        ) {

        model.addAttribute(
                "ranking",
                service.gerarRanking(
                        dataInicio,
                        dataFim
                )
        );

        model.addAttribute(
                "dataInicio",
                dataInicio
        );

        model.addAttribute(
                "dataFim",
                dataFim
        );

        return "separacao-ranking";
        }

    @GetMapping("/ranking/excel")
    public void exportarExcel(
        @RequestParam(required = false) String dataInicio,
        @RequestParam(required = false) String dataFim,
        HttpServletResponse response
    ) throws Exception {

        List<RankingSeparadorDTO> ranking =
        service.gerarRanking(
                dataInicio,
                dataFim
        );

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
                @PathVariable Long id,
                @RequestParam(required = false) String data
        ) {

        service.pausar(id);

        if (data != null && !data.isBlank()) {
                return "redirect:/separacao?data=" + data;
        }

        return "redirect:/separacao";
        }

    @PostMapping("/retomar/{id}")
        public String retomar(
                @PathVariable Long id,
                @RequestParam(required = false) String data
        ) {

        service.retomar(id);

        if (data != null && !data.isBlank()) {
                return "redirect:/separacao?data=" + data;
        }

        return "redirect:/separacao";
        }

    @PostMapping("/excluir/{id}")
        public String excluir(
                @PathVariable Long id,
                Authentication authentication
        ) {

        boolean podeExcluirPedido = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_EXCLUIR_PEDIDO));

        if (!podeExcluirPedido) {
                return "redirect:/separacao";
        }

        service.excluir(id);

        return "redirect:/separacao";
        }
}