package com.bitrx.sistemachamados.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import com.opencsv.CSVReader;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class AnaliseDadosServiceImpl implements AnaliseDadosService {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<String> comparar(
            MultipartFile arquivoA,
            MultipartFile arquivoB,
            String colunaChave
    ) {

        List<String> diferencas = new ArrayList<>();

        try {

            Map<String, String[]> dadosA = lerCsv(arquivoA, colunaChave);
            Map<String, String[]> dadosB = lerCsv(arquivoB, colunaChave);

            for (String chave : dadosA.keySet()) {

                if (!dadosB.containsKey(chave)) {

                    diferencas.add(
                            "Registro existe apenas no arquivo A -> Código: " + chave
                    );

                } else {

                    String[] linhaA = dadosA.get(chave);
                    String[] linhaB = dadosB.get(chave);

                    boolean diferente = false;

                    for (int i = 0; i < Math.min(linhaA.length, linhaB.length); i++) {

                        String valorA = normalizar(linhaA[i]);
                        String valorB = normalizar(linhaB[i]);

                        if (!valorA.equals(valorB)) {

                            diferente = true;
                            break;
                        }
                    }

                    if (diferente) {

                        diferencas.add(
                                "Diferença encontrada no código "
                                        + chave
                                        + " | A = "
                                        + Arrays.toString(linhaA)
                                        + " | B = "
                                        + Arrays.toString(linhaB)
                        );
                    }
                }
            }

            for (String chave : dadosB.keySet()) {

                if (!dadosA.containsKey(chave)) {

                    diferencas.add(
                            "Registro existe apenas no arquivo B -> Código: " + chave
                    );
                }
            }

            if (diferencas.isEmpty()) {

                diferencas.add("Nenhuma diferença encontrada.");
            }

        } catch (Exception e) {

            diferencas.add("Erro ao processar arquivos: " + e.getMessage());
        }

        return diferencas;
    }

    private Map<String, String[]> lerCsv(
        MultipartFile arquivo,
        String colunaChave
    ) throws Exception {

        Map<String, String[]> dados = new HashMap<>();

        CSVReader reader = new CSVReader(
                new InputStreamReader(arquivo.getInputStream())
        );

        List<String[]> linhas = reader.readAll();

        if (linhas.isEmpty()) {
            return dados;
        }

        String[] cabecalho = linhas.get(0);

        int indiceChave = -1;

        for (int i = 0; i < cabecalho.length; i++) {

            if (cabecalho[i]
                    .trim()
                    .replace("\"", "")
                    .equalsIgnoreCase(colunaChave)) {

                indiceChave = i;
                break;
            }
        }

        if (indiceChave == -1) {

            throw new RuntimeException(
                    "Coluna chave não encontrada: " + colunaChave
            );
        }

        for (int i = 1; i < linhas.size(); i++) {

            String[] linha = linhas.get(i);

            if (linha.length > indiceChave) {

                String chave = linha[indiceChave]
                        .trim()
                        .replace("\"", "");

                dados.put(chave, linha);
            }
        }

        return dados;
    }

    private String normalizar(String valor) {

        if (valor == null) {
            return "";
        }

        return valor
                .replace("R$", "")
                .replace("\"", "")
                .replace(" ", "")
                .trim()
                .toLowerCase();
    }

    @Override
    public byte[] gerarExcel(List<String> diferencas) throws Exception {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Diferenças");

        // cabeçalho
        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("Resultado da Comparação");

        int rowNum = 1;

        for (String diferenca : diferencas) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(diferenca);
        }

        sheet.autoSizeColumn(0);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        workbook.write(outputStream);

        workbook.close();

        return outputStream.toByteArray();
    }

}