package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.*;
import com.bitrx.sistemachamados.service.PushNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import com.bitrx.sistemachamados.repository.ChamadoRepository;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
import com.bitrx.sistemachamados.repository.HistoricoChamadoRepository;
import com.bitrx.sistemachamados.repository.TipoAtendimentoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.servlet.http.HttpServletResponse;


@Controller
@RequestMapping("/chamados")
public class ChamadoController {

    @Autowired
    private final ChamadoRepository repository;
    @Autowired
    private final UsuarioRepository usuarioRepository;
    @Autowired
    private final HistoricoChamadoRepository historicoRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private TipoAtendimentoRepository tipoAtendimentoRepository;
    @Autowired
    private PushNotificationService pushNotificationService;

    @Autowired
    public ChamadoController(
            ChamadoRepository repository,
            UsuarioRepository usuarioRepository,
            HistoricoChamadoRepository historicoRepository,
            TipoAtendimentoRepository tipoAtendimentoRepository,
            SimpMessagingTemplate messagingTemplate,
            PushNotificationService pushNotificationService) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.historicoRepository = historicoRepository;
        this.tipoAtendimentoRepository = tipoAtendimentoRepository;
        this.messagingTemplate = messagingTemplate;
        this.pushNotificationService = pushNotificationService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) TipoSolicitacao tipo,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(required = false) String search,
                         Model model,
                         Authentication authentication) {

        String username = authentication.getName();

        Usuario usuarioLogado = usuarioRepository
                .findByUsername(username)
                .orElseThrow();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        boolean isTecnico = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_TECNICO"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("dataAbertura").descending());

        Page<Chamado> pagina;

        if (search != null && !search.isBlank()) {

            if (isAdmin || isTecnico) {
                pagina = repository.buscarPorDescricaoOuId(search, pageable);
            } else {
                pagina = repository.buscarPorUsuarioEDescricao(usuarioLogado, search, pageable);
            }
        } else {

            if (isAdmin || isTecnico) {

                if (tipo != null) {
                    pagina = repository.findByTipoSolicitacao(tipo, pageable);
                } else {
                    pagina = repository.findAll(pageable);
                }

            } else {

                if (tipo != null) {
                    pagina = repository
                            .findByUsuarioAndTipoSolicitacao(usuarioLogado, tipo, pageable);
                } else {
                    pagina = repository.findByUsuario(usuarioLogado, pageable);
                }
            }
        }

        List<Chamado> chamados = pagina.getContent();

        for (Chamado c : chamados) {
            c.definirCorPelaEmpresa();
            c.definirCorPelaPrioridade();
        }

        Map<Long, Boolean> mapaHistorico = new HashMap<>();

        for (Chamado c : chamados) {
            mapaHistorico.put(
                    c.getId(),
                    historicoRepository.existsByChamadoId(c.getId())
            );
        }

        model.addAttribute("chamados", chamados);
        model.addAttribute("mapaHistorico", mapaHistorico);
        model.addAttribute("tipoSelecionado", tipo);
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("search", search);

        model.addAttribute("paginaAtual", page);
        model.addAttribute("totalPaginas", pagina.getTotalPages());
        model.addAttribute("totalItens", pagina.getTotalElements());

        return "lista-chamados";
    }

    @GetMapping("/novo")
    public String novo(Model model) {

        Chamado chamado = new Chamado();
        chamado.setTipoSolicitacao(TipoSolicitacao.ATENDIMENTO);

        model.addAttribute("chamado", chamado);

        model.addAttribute("tiposAtendimento", tipoAtendimentoRepository.findAll());
        return "form-chamado";
    }

    @PostMapping
    public String salvar(@ModelAttribute Chamado chamadoForm,
                         @RequestParam(value = "tecnicoId", required = false) Long tecnicoId,
                         @RequestParam("arquivo") MultipartFile[] arquivos,
                         @RequestParam(value = "novoAndamento", required = false) String novoAndamento,
                         Authentication authentication) throws IOException {

        String username = authentication.getName();

        Usuario usuarioLogado = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        Chamado chamado;
        StatusChamado statusAntigo = null;

        if (chamadoForm.getId() != null) {

            chamado = repository.findById(chamadoForm.getId())
                    .orElseThrow(() -> new RuntimeException("Chamado não encontrado"));

            statusAntigo = chamado.getStatus();
            Prioridade prioridadeAntiga = chamado.getPrioridade();
            Usuario tecnicoAntigo = chamado.getTecnico();
            LocalDateTime dataPrevisaoAntiga = chamado.getDataPrevisao();
            String andamentoAntigo = chamado.getAndamentoDescricao();

            Usuario tecnicoNovo = null;
            if (tecnicoId != null) {
                tecnicoNovo = usuarioRepository.findById(tecnicoId)
                        .orElseThrow(() -> new RuntimeException("Técnico não encontrado"));
            }

            if (statusAntigo != chamadoForm.getStatus()) {

                HistoricoChamado historico = new HistoricoChamado();
                historico.setChamado(chamado);
                historico.setUsuario(usuarioLogado);
                historico.setDescricaoAlteracao(
                        "Status alterado de '" + statusAntigo.name() +
                        "' para '" + chamadoForm.getStatus().name() + "'"
                );

                historicoRepository.save(historico);
            }


            if (!Objects.equals(prioridadeAntiga, chamadoForm.getPrioridade())) {

                HistoricoChamado historico = new HistoricoChamado();
                historico.setChamado(chamado);
                historico.setUsuario(usuarioLogado);
                historico.setDescricaoAlteracao(
                        "Prioridade alterada de '" + prioridadeAntiga +
                                "' para '" + chamadoForm.getPrioridade() + "'"
                );

                historicoRepository.save(historico);
            }

            if (!Objects.equals(
                    tecnicoAntigo != null ? tecnicoAntigo.getId() : null,
                    tecnicoNovo != null ? tecnicoNovo.getId() : null)) {

                String nomeAntigo = tecnicoAntigo != null ? tecnicoAntigo.getUsername() : "Nenhum";
                String nomeNovo = tecnicoNovo != null ? tecnicoNovo.getUsername() : "Nenhum";

                HistoricoChamado historico = new HistoricoChamado();
                historico.setChamado(chamado);
                historico.setUsuario(usuarioLogado);
                historico.setDescricaoAlteracao(
                        "Técnico alterado de '" + nomeAntigo +
                                "' para '" + nomeNovo + "'"
                );

                historicoRepository.save(historico);
            }

            if (chamadoForm.getDataPrevisao() != null &&
                    !Objects.equals(dataPrevisaoAntiga, chamadoForm.getDataPrevisao())) {

                HistoricoChamado historico = new HistoricoChamado();
                historico.setChamado(chamado);
                historico.setUsuario(usuarioLogado);
                historico.setDescricaoAlteracao(
                        "Data de Previsão alterada de '" + dataPrevisaoAntiga +
                                "' para '" + chamadoForm.getDataPrevisao() + "'"
                );

                historicoRepository.save(historico);
            }

            if (novoAndamento != null && !novoAndamento.trim().isEmpty()) {

                HistoricoChamado historico = new HistoricoChamado();
                historico.setChamado(chamado);
                historico.setUsuario(usuarioLogado);
                historico.setDescricaoAlteracao("Andamento: " + novoAndamento);

                historicoRepository.save(historico);

                chamado.setAndamentoDescricao(novoAndamento);
            }

            chamado.setTipoSolicitacao(chamadoForm.getTipoSolicitacao());
            chamado.setTipoAtendimento(chamadoForm.getTipoAtendimento());
            chamado.setDescricao(chamadoForm.getDescricao());
            chamado.setStatus(chamadoForm.getStatus());
            chamado.setPrioridade(chamadoForm.getPrioridade());
            chamado.setAndamentoDescricao(chamadoForm.getAndamentoDescricao());
            chamado.setTecnico(tecnicoNovo);
            if (chamadoForm.getDataPrevisao() != null) {
                chamado.setDataPrevisao(chamadoForm.getDataPrevisao());
            }

            if (chamadoForm.getStatus() == StatusChamado.FINALIZADO
                    && chamado.getDataFinalizacao() == null) {

                chamado.setDataFinalizacao(LocalDateTime.now());
            }
        }

        else {

            chamado = chamadoForm;
            chamado.setUsuario(usuarioLogado);
            chamado.setDataAbertura(LocalDateTime.now());

            if (chamado.getDataPrevisao() == null) {
                chamado.setDataPrevisao(
                        chamado.getDataAbertura().plusHours(24)
                );
            }

            if (tecnicoId != null) {
                Usuario tecnico = usuarioRepository.findById(tecnicoId)
                        .orElseThrow(() -> new RuntimeException("Técnico não encontrado"));

                chamado.setTecnico(tecnico);
            }
        }

        if (arquivos != null) {

            Path caminho = Paths.get(System.getProperty("user.dir"), "uploads");
            Files.createDirectories(caminho);

            for (MultipartFile arquivo : arquivos) {

                if (arquivo.isEmpty()) continue;

                if (arquivo.getSize() > 10_000_000) {
                    throw new RuntimeException("Arquivo muito grande");
                }

                String contentType = arquivo.getContentType();
                if (contentType == null ||
                        (!contentType.startsWith("image/")
                                && !contentType.equals("application/pdf"))) {
                    throw new RuntimeException("Tipo não permitido");
                }

                String nomeArquivo = UUID.randomUUID() + "_" + arquivo.getOriginalFilename();

                Path arquivoPath = caminho.resolve(nomeArquivo);

                Files.copy(
                        arquivo.getInputStream(),
                        arquivoPath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                Anexo anexo = new Anexo();
                anexo.setNomeArquivo(nomeArquivo);
                anexo.setChamado(chamado);

                chamado.getAnexos().add(anexo);
            }
        }

        boolean novoChamado = (chamadoForm.getId() == null);

        repository.save(chamado);

        if (chamado.getStatus() == StatusChamado.EM_ANDAMENTO
        && statusAntigo != StatusChamado.EM_ANDAMENTO) {

            System.out.println("Subscriptions: " + PushController.subscriptions.size());

            for (PushSubscription sub : PushController.subscriptions) {
                pushNotificationService.enviarNotificacao(
                        sub,
                        "Chamado em atendimento",
                        "Chamado #" + chamado.getId() + " iniciado"
                );

            }
        }

        if (novoChamado) {
            messagingTemplate.convertAndSend(
                    "/topic/admin-tecnico",
                    Map.of("texto", "Novo chamado #" + chamado.getId() + " aberto por " + usuarioLogado.getUsername())
            );
        }

        return "redirect:/chamados";
    }

    @GetMapping("/editar/{id}")
    public String editarChamado(@PathVariable Long id,
                                @RequestParam(required = false) Integer page,
                                @RequestParam(required = false) String tipo, 
                                Model model) {

        Chamado chamado = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));

        model.addAttribute("chamado", chamado);

        model.addAttribute("page", page);
        model.addAttribute("tipo", tipo);

        model.addAttribute("tecnicos",
            usuarioRepository.findByRolesContaining("ROLE_TECNICO"));

        model.addAttribute("historico",
                historicoRepository.findByChamadoIdOrderByDataAlteracaoDesc(id));

        model.addAttribute(
                "tiposAtendimento",
                tipoAtendimentoRepository.findAll()
        );

        return "editar-chamado";
    }

    @GetMapping("/anexo/{nome}")
    public ResponseEntity<Resource> visualizarAnexo(@PathVariable String nome) throws IOException {

        Path caminho = Paths.get(System.getProperty("user.dir"), "uploads").resolve(nome);

        Resource resource = new UrlResource(caminho.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("Arquivo não encontrado");
        }

        String contentType = Files.probeContentType(caminho);

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nome + "\"")
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }

    @GetMapping("/exportar")
    public void exportarExcel(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=chamados.xlsx");

        List<Chamado> chamados = repository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Chamados");

        // Cabeçalho
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("ID");
        headerRow.createCell(1).setCellValue("Tipo de Atendimento");
        headerRow.createCell(2).setCellValue("Descrição");
        headerRow.createCell(3).setCellValue("Status");
        headerRow.createCell(4).setCellValue("Prioridade");
        headerRow.createCell(5).setCellValue("Usuário");
        headerRow.createCell(6).setCellValue("Técnico");
        headerRow.createCell(7).setCellValue("Data Abertura");
        headerRow.createCell(8).setCellValue("Data Finalização");
        headerRow.createCell(9).setCellValue("Previsão");

        int rowNum = 1;

        for (Chamado chamado : chamados) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(chamado.getId());
            row.createCell(1).setCellValue(
                    chamado.getTipoAtendimento() != null
                            ? chamado.getTipoAtendimento().getNome()
                            : ""
            );
            row.createCell(2).setCellValue(chamado.getDescricao());
            row.createCell(3).setCellValue(chamado.getStatus().name());
            row.createCell(4).setCellValue(
                    chamado.getPrioridade() != null ? chamado.getPrioridade().name() : ""
            );
            row.createCell(5).setCellValue(
                    chamado.getUsuario() != null ? chamado.getUsuario().getUsername() : ""
            );
            row.createCell(6).setCellValue(
                    chamado.getTecnico() != null ? chamado.getTecnico().getUsername() : ""
            );
            row.createCell(7).setCellValue(
                    chamado.getDataAbertura() != null ? chamado.getDataAbertura().toString() : ""
            );
            row.createCell(8).setCellValue(
                    chamado.getDataFinalizacao() != null ? chamado.getDataFinalizacao().toString() : ""
            );
            row.createCell(9).setCellValue(
                    chamado.getDataPrevisao() != null
                            ? chamado.getDataPrevisao().toString()
                            : ""
            );
        }

        // Ajustar largura automática
        for (int i = 0; i <= 9; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @GetMapping("/finalizar/{id}")
    public String telaFinalizar(@PathVariable Long id, Model model) {

        Chamado chamado = repository.findById(id).orElseThrow();

        model.addAttribute("chamado", chamado);

        return "finalizar-chamado";
    }

    @PostMapping("/finalizar")
    public String finalizarChamado(
            @RequestParam Long id,
            @RequestParam String solucao,
            Authentication authentication) {

        Chamado chamado = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chamado não encontrado"));

        StatusChamado statusAntigo = chamado.getStatus();

        String username = authentication.getName();

        Usuario usuarioLogado = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        chamado.setStatus(StatusChamado.FINALIZADO);
        chamado.setSolucao(solucao);
        chamado.setDataFinalizacao(LocalDateTime.now());

        HistoricoChamado historico = new HistoricoChamado();
        historico.setChamado(chamado);
        historico.setUsuario(usuarioLogado);
        historico.setDescricaoAlteracao(
                "Chamado finalizado. Status de '" + statusAntigo.name() +
                "' para 'FINALIZADO'");

        historicoRepository.save(historico);

        repository.save(chamado);

        return "redirect:/chamados";
    }

    @GetMapping("/detalhe/{id}")
    public String detalhe(@PathVariable Long id, Model model) {

        Chamado chamado = repository.findById(id)
                .orElseThrow();

        model.addAttribute("chamado", chamado);
        model.addAttribute("historico",
                historicoRepository.findByChamadoIdOrderByDataAlteracaoDesc(id));

        return "detalhe-chamado";
    }

    @GetMapping("/acompanhar/{id}")
    public String acompanharChamado(@PathVariable Long id, Model model) {

    Chamado chamado = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chamado não encontrado"));

    List<HistoricoChamado> historicos = chamado.getHistoricos();

    List<HistoricoChamado> andamentos = historicos.stream()
            .filter(h -> h.getDescricaoAlteracao() != null &&
                    h.getDescricaoAlteracao().startsWith("Andamento:"))
            .sorted(Comparator.comparing(HistoricoChamado::getDataAlteracao).reversed())
            .toList();

    model.addAttribute("chamado", chamado);
    model.addAttribute("andamentos", andamentos);

    if (!andamentos.isEmpty()) {
        model.addAttribute("ultimoAndamento", andamentos.get(0));
    }

    return "acompanhar"; // ou "chamados/acompanhar"
    }
    
}