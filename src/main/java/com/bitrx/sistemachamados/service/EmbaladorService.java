package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.Embalador;

import java.util.List;

public interface EmbaladorService {

    List<Embalador> listarTodos();

    void alterarStatus(Long id, boolean ativo);
}
