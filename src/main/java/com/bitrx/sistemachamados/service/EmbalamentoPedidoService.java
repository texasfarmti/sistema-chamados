package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.dto.RankingEmbaladorDTO;
import com.bitrx.sistemachamados.model.EmbalamentoPedido;
import com.bitrx.sistemachamados.model.Embalador;
import com.bitrx.sistemachamados.model.Representante;

import java.math.BigDecimal;
import java.util.List;

public interface EmbalamentoPedidoService {

    void iniciar(
            String cliente,
            String observacao,
            Long representanteId,
            List<Long> embaladorIds,
            BigDecimal valorPedido
    );

    void finalizar(Long id);

    List<EmbalamentoPedido> listar();

    List<EmbalamentoPedido> listarPorData(String data);

    List<Embalador> listarEmbaladores();

    List<Representante> listarRepresentantes();

    List<RankingEmbaladorDTO> gerarRanking(
        String dataInicio,
        String dataFim,
        Long representanteId
        );

    EmbalamentoPedido buscarPorId(Long id);

    void atualizarEmbaladores(
            Long pedidoId,
            List<Long> embaladorIds
    );

    void atualizarPedido(
                Long pedidoId,
                String cliente,
                String observacao,
                Long representanteId,
                BigDecimal valorPedido,
                List<Long> embaladorIds,
                List<Long> percentualEmbaladorIds,
                List<BigDecimal> percentuais,
                boolean podeEditarFinalizado,
                boolean podeAlterarPercentuais
        );

        void pausar(Long id);

        void retomar(Long id);

        void excluir(Long id);

        List<EmbalamentoPedido> listarPorFiltro(
                String data,
                String cliente,
                Long embaladorId,
                Long representanteId,
                String ordenarPor
        );
}
