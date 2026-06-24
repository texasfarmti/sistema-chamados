package com.bitrx.sistemachamados.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AnaliseDadosService {

    List<String> comparar(
            MultipartFile arquivoA,
            MultipartFile arquivoB,
            String colunaChave
    );

    byte[] gerarExcel(List<String> diferencas) throws Exception;

}