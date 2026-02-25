package com.bitrx.sistemachamados.controller;

import org.springframework.security.core.Authentication;
import com.bitrx.sistemachamados.model.Chamado;
import com.bitrx.sistemachamados.model.Usuario;
import com.bitrx.sistemachamados.repository.ChamadoRepository;
import com.bitrx.sistemachamados.repository.UsuarioRepository;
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
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@Controller
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoController(ChamadoRepository repository,
                             UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTAR TODOS
    @GetMapping
    public String listar(Model model, Authentication authentication) {

        String username = authentication.getName();

        Usuario usuarioLogado = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("chamados", repository.findAll());
        } else {
            model.addAttribute("chamados", repository.findByUsuario(usuarioLogado));
        }

        return "lista-chamados";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("chamado", new Chamado());
        return "form-chamado";
    }

    @PostMapping
    public String salvar(@ModelAttribute Chamado chamadoForm,
                         @RequestParam("arquivo") MultipartFile arquivo,
                         Authentication authentication) throws IOException {

        Chamado chamado;

        if (chamadoForm.getId() != null) {

            chamado = repository.findById(chamadoForm.getId())
                    .orElseThrow(() -> new RuntimeException("Chamado não encontrado"));

            chamado.setTitulo(chamadoForm.getTitulo());
            chamado.setDescricao(chamadoForm.getDescricao());
            chamado.setStatus(chamadoForm.getStatus());
            chamado.setPrioridade(chamadoForm.getPrioridade());

            if ("FINALIZADO".equals(chamadoForm.getStatus()) &&
                    chamado.getDataFinalizacao() == null) {

                chamado.setDataFinalizacao(LocalDateTime.now());
            }

        }

        else {

            String username = authentication.getName();

            Usuario usuarioLogado = usuarioRepository
                    .findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

            chamado = chamadoForm;
            chamado.setUsuario(usuarioLogado);
            chamado.setDataAbertura(LocalDateTime.now());
        }

        if (!arquivo.isEmpty()) {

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

            Path caminho = Paths.get(System.getProperty("user.dir"), "uploads");
            Files.createDirectories(caminho);

            Path arquivoPath = caminho.resolve(nomeArquivo);

            Files.copy(
                    arquivo.getInputStream(),
                    arquivoPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            chamado.setAnexo(nomeArquivo);
        }

        repository.save(chamado);

        return "redirect:/chamados";
    }

    @GetMapping("/editar/{id}")
    public String editarChamado(@PathVariable Long id, Model model) {
        Chamado chamado = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("chamado", chamado);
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
        headerRow.createCell(1).setCellValue("Título");
        headerRow.createCell(2).setCellValue("Descrição");
        headerRow.createCell(3).setCellValue("Status");
        headerRow.createCell(4).setCellValue("Prioridade");
        headerRow.createCell(5).setCellValue("Usuário");
        headerRow.createCell(6).setCellValue("Data Abertura");
        headerRow.createCell(7).setCellValue("Data Finalização");

        int rowNum = 1;

        for (Chamado chamado : chamados) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(chamado.getId());
            row.createCell(1).setCellValue(chamado.getTitulo());
            row.createCell(2).setCellValue(chamado.getDescricao());
            row.createCell(3).setCellValue(chamado.getStatus());
            row.createCell(4).setCellValue(
                    chamado.getPrioridade() != null ? chamado.getPrioridade().name() : ""
            );
            row.createCell(5).setCellValue(
                    chamado.getUsuario() != null ? chamado.getUsuario().getUsername() : ""
            );
            row.createCell(6).setCellValue(
                    chamado.getDataAbertura() != null ? chamado.getDataAbertura().toString() : ""
            );
            row.createCell(7).setCellValue(
                    chamado.getDataFinalizacao() != null ? chamado.getDataFinalizacao().toString() : ""
            );
        }

        // Ajustar largura automática
        for (int i = 0; i <= 7; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}