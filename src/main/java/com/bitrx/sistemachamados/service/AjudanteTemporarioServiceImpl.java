package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.AjudanteTemporario;
import com.bitrx.sistemachamados.model.Embalador;
import com.bitrx.sistemachamados.repository.AjudanteTemporarioRepository;
import com.bitrx.sistemachamados.repository.EmbaladorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AjudanteTemporarioServiceImpl
        implements AjudanteTemporarioService {

    private final AjudanteTemporarioRepository ajudanteRepository;
    private final EmbaladorRepository embaladorRepository;

    @Override
    public List<AjudanteTemporario> listar() {

        return ajudanteRepository.findAllByOrderByNomeAsc();
    }

    @Override
    public AjudanteTemporario buscarPorId(Long id) {

        return ajudanteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ajudante temporário não encontrado.")
                );
    }

    @Transactional
    @Override
    public void salvar(Long id, String nome, boolean ativo) {

        String nomeNormalizado = nome == null ? "" : nome.trim();

        if (nomeNormalizado.isBlank()) {
            throw new RuntimeException(
                    "O nome do ajudante temporário deve ser informado."
            );
        }

        AjudanteTemporario ajudante;
        Embalador embalador;

        if (id == null) {
            validarNomeDuplicado(nomeNormalizado, null, null);

            embalador = Embalador.builder()
                    .nome(nomeNormalizado)
                    .ativo(ativo)
                    .build();

            embaladorRepository.save(embalador);

            ajudante = AjudanteTemporario.builder()
                    .nome(nomeNormalizado)
                    .ativo(ativo)
                    .embalador(embalador)
                    .build();
        } else {
            ajudante = buscarPorId(id);
            embalador = ajudante.getEmbalador();

            validarNomeDuplicado(
                    nomeNormalizado,
                    ajudante.getId(),
                    embalador.getId()
            );

            ajudante.setNome(nomeNormalizado);
            ajudante.setAtivo(ativo);

            embalador.setNome(nomeNormalizado);
            embalador.setAtivo(ativo);
            embaladorRepository.save(embalador);
        }

        ajudanteRepository.save(ajudante);
    }

    private void validarNomeDuplicado(
            String nome,
            Long ajudanteId,
            Long embaladorVinculadoId
    ) {

        ajudanteRepository.findByNomeIgnoreCase(nome)
                .filter(existente ->
                        ajudanteId == null
                                || !existente.getId().equals(ajudanteId)
                )
                .ifPresent(existente -> {
                    throw new RuntimeException(
                            "Já existe um ajudante temporário com esse nome."
                    );
                });

        embaladorRepository.findByNomeIgnoreCase(nome)
                .filter(existente ->
                        embaladorVinculadoId == null
                                || !existente.getId().equals(
                                        embaladorVinculadoId
                                )
                )
                .ifPresent(existente -> {
                    throw new RuntimeException(
                            "Já existe um embalador com esse nome."
                    );
                });
    }
}
