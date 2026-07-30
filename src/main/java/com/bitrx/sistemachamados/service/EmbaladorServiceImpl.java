package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.Embalador;
import com.bitrx.sistemachamados.repository.AjudanteTemporarioRepository;
import com.bitrx.sistemachamados.repository.EmbaladorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbaladorServiceImpl implements EmbaladorService {

    private final EmbaladorRepository embaladorRepository;
    private final AjudanteTemporarioRepository ajudanteRepository;

    @Override
    public List<Embalador> listarTodos() {

        return embaladorRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    @Override
    public void alterarStatus(Long id, boolean ativo) {

        Embalador embalador = embaladorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Embalador não encontrado.")
                );

        embalador.setAtivo(ativo);
        embaladorRepository.save(embalador);

        ajudanteRepository.findByEmbaladorId(id)
                .ifPresent(ajudante -> {
                    ajudante.setAtivo(ativo);
                    ajudanteRepository.save(ajudante);
                });
    }
}
