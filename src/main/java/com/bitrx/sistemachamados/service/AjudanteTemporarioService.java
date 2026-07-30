package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.AjudanteTemporario;

import java.util.List;

public interface AjudanteTemporarioService {

    List<AjudanteTemporario> listar();

    AjudanteTemporario buscarPorId(Long id);

    void salvar(Long id, String nome, boolean ativo);
}
