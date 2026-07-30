package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.dto.RankingEmbaladorDTO;
import com.bitrx.sistemachamados.service.EmbalamentoPedidoService;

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
@RequestMapping("/embalamento-pedido")
@RequiredArgsConstructor
public class EmbalamentoPedidoController {

        private static final String PERMISSAO_EDITAR_FINALIZADO =
        "PERMISSAO_EDITAR_SEPARACAO_FINALIZADA";

        private static final String PERMISSAO_EXCLUIR_PEDIDO =
        "PERMISSAO_EXCLUIR_PEDIDO";

        private static final String PERMISSAO_VERIFICA_RANKING =
        "PERMISSAO_VERIFICA_RANKING";

        private static final String PERMISSAO_ALTERAR_PERCENTUAL =
        "PERMISSAO_ALTERAR_PERCENTUAL_SEPARADOR";

        private static final String PERMISSAO_GERENCIAR_AJUDANTES =
        "PERMISSAO_GERENCIAR_AJUDANTES_TEMPORARIOS";

        private static final String PERMISSAO_GERENCIAR_EMBALADORES =
        "PERMISSAO_GERENCIAR_EMBALADORES";

    private final EmbalamentoPedidoService service;

        @GetMapping
        public String index(
                @RequestParam(required = false) String data,
                @RequestParam(required = false) String cliente,
                @RequestParam(required = false) Long embaladorId,
                @RequestParam(required = false) Long representanteId,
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

        boolean podeGerenciarAjudantes = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_GERENCIAR_AJUDANTES));

        boolean podeGerenciarEmbaladores = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(PERMISSAO_GERENCIAR_EMBALADORES));

        if (data == null || data.isBlank()) {
        data = LocalDate.now().toString();
        }

        model.addAttribute(
                "pedidos",
                service.listarPorFiltro(
                        data,
                        cliente,
                        embaladorId,
                        representanteId,
                        ordenarPor
                )
        );

        model.addAttribute("dataFiltro", data);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("ordenarPor", ordenarPor);
        model.addAttribute("embaladorFiltro", embaladorId);
        model.addAttribute("representanteFiltro", representanteId);
        model.addAttribute("embaladores", service.listarEmbaladores());
        model.addAttribute("representantes", service.listarRepresentantes());
        model.addAttribute("podeEditarFinalizado", podeEditarFinalizado);
        model.addAttribute("podeExcluirPedido", podeExcluirPedido);
        model.addAttribute("podeVerRanking", podeVerRanking);
        model.addAttribute(
                "podeGerenciarAjudantes",
                podeGerenciarAjudantes
        );
        model.addAttribute(
                "podeGerenciarEmbaladores",
                podeGerenciarEmbaladores
        );
        model.addAttribute("dataFiltro", data);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("ordenarPor", ordenarPor);

        return "embalamento";
    }

    @PostMapping("/iniciar")
    public String iniciar(
            @RequestParam String cliente,
            @RequestParam(required = false) String observacao,
            @RequestParam Long representanteId,
            @RequestParam List<Long> embaladorIds,
            @RequestParam BigDecimal valorPedido
    ) {

        service.iniciar(
                cliente,
                observacao,
                representanteId,
                embaladorIds,
                valorPedido
        );

        return "redirect:/embalamento-pedido";
    }

    @PostMapping("/finalizar/{id}")
        public String finalizar(
                @PathVariable Long id,
                @RequestParam(required = false) String data
        ) {

        service.finalizar(id);

        if (data != null && !data.isBlank()) {
                return "redirect:/embalamento-pedido?data=" + data;
        }

        return "redirect:/embalamento-pedido";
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

            return "redirect:/embalamento-pedido";
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute(
                "embaladores",
                service.listarEmbaladores()
        );
        model.addAttribute(
                "representantes",
                service.listarRepresentantes()
        );
        model.addAttribute("dataFiltro", data);
        model.addAttribute(
                "podeAlterarPercentuais",
                podeAlterarPercentuais
        );

        return "embalamento-editar";
    }

    @PostMapping("/editar/{id}")
        public String salvarEdicao(
                @PathVariable Long id,
                @RequestParam String cliente,
                @RequestParam(required = false) String observacao,
                @RequestParam Long representanteId,
                @RequestParam BigDecimal valorPedido,
                @RequestParam List<Long> embaladorIds,
                @RequestParam(
                        required = false,
                        name = "percentualEmbaladorIds"
                )
                List<Long> percentualEmbaladorIds,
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

            return "redirect:/embalamento-pedido";
        }

        service.atualizarPedido(
                id,
                cliente,
                observacao,
                representanteId,
                valorPedido,
                embaladorIds,
                percentualEmbaladorIds,
                percentuais,
                podeEditarFinalizado,
                podeAlterarPercentuais
        );

        if (data != null && !data.isBlank()) {
        return "redirect:/embalamento-pedido?data=" + data;
        }

        return "redirect:/embalamento-pedido";
    }

    @GetMapping("/ranking")
        public String ranking(
                @RequestParam(required = false) String dataInicio,
                @RequestParam(required = false) String dataFim,
                @RequestParam(required = false) Long representanteId,
                Model model
        ) {

        model.addAttribute(
                "ranking",
                service.gerarRanking(
                        dataInicio,
                        dataFim,
                        representanteId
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
        model.addAttribute(
                "representanteFiltro",
                representanteId
        );
        model.addAttribute(
                "representantes",
                service.listarRepresentantes()
        );

        return "embalamento-ranking";
        }

    @GetMapping("/ranking/excel")
    public void exportarExcel(
        @RequestParam(required = false) String dataInicio,
        @RequestParam(required = false) String dataFim,
        @RequestParam(required = false) Long representanteId,
        HttpServletResponse response
    ) throws Exception {

        List<RankingEmbaladorDTO> ranking =
        service.gerarRanking(
                dataInicio,
                dataFim,
                representanteId
        );

        Workbook workbook =
                new XSSFWorkbook();

        Sheet sheet =
                workbook.createSheet("Ranking");

        Row header =
                sheet.createRow(0);

        header.createCell(0)
                .setCellValue("Embalador");

        header.createCell(1)
                .setCellValue("Pedidos");

        header.createCell(2)
                .setCellValue("Valor Total");

        int linha = 1;

        for (RankingEmbaladorDTO r : ranking) {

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
                "attachment; filename=ranking-embaladores.xlsx"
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
                return "redirect:/embalamento-pedido?data=" + data;
        }

        return "redirect:/embalamento-pedido";
    }

    @PostMapping("/retomar/{id}")
        public String retomar(
                @PathVariable Long id,
                @RequestParam(required = false) String data
        ) {

        service.retomar(id);

        if (data != null && !data.isBlank()) {
                return "redirect:/embalamento-pedido?data=" + data;
        }

        return "redirect:/embalamento-pedido";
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
                return "redirect:/embalamento-pedido";
        }

        service.excluir(id);

        return "redirect:/embalamento-pedido";
    }
}
