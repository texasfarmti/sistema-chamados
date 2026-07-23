package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.dto.RankingSeparadorDTO;
import com.bitrx.sistemachamados.model.SeparacaoPedido;
import com.bitrx.sistemachamados.model.Separador;

import java.math.BigDecimal;
import java.util.List;

public interface SeparacaoPedidoService {

    void iniciar(
            String cliente,
            List<Long> separadorIds,
            BigDecimal valorPedido
    );

    void finalizar(Long id);

    List<SeparacaoPedido> listar();

    List<SeparacaoPedido> listarPorData(String data);

    List<Separador> listarSeparadores();

    List<RankingSeparadorDTO> gerarRanking(
        String dataInicio,
        String dataFim
        );

    SeparacaoPedido buscarPorId(Long id);

    void atualizarSeparadores(
            Long pedidoId,
            List<Long> separadorIds
    );

    void atualizarPedido(
                Long pedidoId,
                String cliente,
                BigDecimal valorPedido,
                List<Long> separadorIds,
                List<Long> percentualSeparadorIds,
                List<BigDecimal> percentuais,
                boolean podeEditarFinalizado,
                boolean podeAlterarPercentuais
        );

        void pausar(Long id);

        void retomar(Long id);

        void excluir(Long id);

        List<SeparacaoPedido> listarPorFiltro(
                String data,
                String cliente,
                Long separadorId,
                String ordenarPor
        );
}