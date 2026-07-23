package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.dto.RankingSeparadorDTO;
import com.bitrx.sistemachamados.model.SeparacaoPedido;
import com.bitrx.sistemachamados.model.SeparacaoPedidoPercentual;
import com.bitrx.sistemachamados.model.Separador;
import com.bitrx.sistemachamados.repository.SeparacaoPedidoRepository;
import com.bitrx.sistemachamados.repository.SeparadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.math.RoundingMode;
import java.util.Map;
import java.time.Duration;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SeparacaoPedidoServiceImpl
        implements SeparacaoPedidoService {

    private final SeparacaoPedidoRepository repository;
    private final SeparadorRepository separadorRepository;

    @Transactional
    @Override
        public void iniciar(
                String cliente,
                List<Long> separadorIds,
                BigDecimal valorPedido
        ) {

        List<Separador> separadores =
                separadorRepository.findAllById(separadorIds);

        if (separadores.isEmpty()) {
                throw new RuntimeException(
                        "Nenhum separador encontrado"
                );
        }

        SeparacaoPedido pedido =
            SeparacaoPedido.builder()
                    .cliente(cliente)
                    .separadores(separadores)
                    .dataInicio(LocalDateTime.now())
                    .valorPedido(valorPedido)
                    .status("EM_ANDAMENTO")
                    .build();

                aplicarDivisaoIgual(
                        pedido,
                        separadores
                );

        repository.save(pedido);
        }

    @Override
    public void finalizar(Long id) {

        SeparacaoPedido pedido =
                repository.findById(id)
                        .orElseThrow();

        pedido.setDataFim(LocalDateTime.now());

        pedido.setStatus("FINALIZADO");

        repository.save(pedido);
    }

    @Override
    public List<SeparacaoPedido> listar() {

        return repository.findAll();
    }

    @Override
    public List<Separador> listarSeparadores() {

        return separadorRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Override
        public List<SeparacaoPedido> listarPorData(String data) {

        LocalDateTime inicio =
                java.time.LocalDate.parse(data)
                        .atStartOfDay();

        LocalDateTime fim =
                java.time.LocalDate.parse(data)
                        .atTime(23,59,59);

        return repository.findByDataInicioBetween(
                inicio,
                fim
        );
        }

        @Override
        public SeparacaoPedido buscarPorId(Long id) {

        return repository.findById(id)
                .orElseThrow();
        }

        @Override
        public void atualizarSeparadores(
                Long pedidoId,
                List<Long> separadorIds
        ) {

        SeparacaoPedido pedido =
                repository.findById(pedidoId)
                        .orElseThrow();

        List<Separador> separadores =
                separadorRepository.findAllById(separadorIds);

        pedido.setSeparadores(separadores);

        repository.save(pedido);
        }

        @Transactional
        @Override
        public void atualizarPedido(
                Long pedidoId,
                String cliente,
                BigDecimal valorPedido,
                List<Long> separadorIds,
                List<Long> percentualSeparadorIds,
                List<BigDecimal> percentuais,
                boolean podeEditarFinalizado,
                boolean podeAlterarPercentuais
        ) {

        SeparacaoPedido pedido = repository.findById(pedidoId)
                .orElseThrow(() ->
                        new RuntimeException("Pedido não encontrado.")
                );

        if ("FINALIZADO".equals(pedido.getStatus())
                && !podeEditarFinalizado) {

                throw new RuntimeException(
                        "Você não possui permissão para editar pedidos finalizados."
                );
        }

        if (separadorIds == null || separadorIds.isEmpty()) {
                throw new RuntimeException(
                        "O pedido deve possuir pelo menos um separador."
                );
        }

        List<Separador> separadores =
                separadorRepository.findAllById(separadorIds);

        if (separadores.size() != separadorIds.size()) {
                throw new RuntimeException(
                        "Um ou mais separadores informados não foram encontrados."
                );
        }

        boolean separadoresForamAlterados =
                separadoresForamAlterados(
                        pedido.getSeparadores(),
                        separadores
                );

        pedido.setCliente(cliente);
        pedido.setValorPedido(valorPedido);
        pedido.setSeparadores(separadores);

        if (podeAlterarPercentuais
                && percentualSeparadorIds != null
                && percentuais != null
                && !percentuais.isEmpty()) {

                aplicarPercentuaisPersonalizados(
                        pedido,
                        separadores,
                        percentualSeparadorIds,
                        percentuais
                );

        } else if (separadoresForamAlterados
                || pedido.getPercentuais() == null
                || pedido.getPercentuais().isEmpty()) {

                aplicarDivisaoIgual(
                        pedido,
                        separadores
                );
        }

        repository.save(pedido);
        }

        @Override
        public List<RankingSeparadorDTO> gerarRanking(
                String dataInicio,
                String dataFim
        ) {

        LocalDateTime inicio;
        LocalDateTime fim;

        if (dataInicio != null && !dataInicio.isBlank()
                && dataFim != null && !dataFim.isBlank()) {

                inicio = LocalDate.parse(dataInicio)
                        .atStartOfDay();

                fim = LocalDate.parse(dataFim)
                        .atTime(23, 59, 59);

        } else {

                LocalDate hoje = LocalDate.now();

                inicio = hoje.with(DayOfWeek.MONDAY)
                        .atStartOfDay();

                fim = hoje.with(DayOfWeek.SUNDAY)
                        .atTime(23, 59, 59);
        }

        List<SeparacaoPedido> pedidos =
                repository.findByDataInicioBetween(
                        inicio,
                        fim
                );

        Map<String, BigDecimal> valores =
                new HashMap<>();

        Map<String, Long> quantidades =
                new HashMap<>();

        for (SeparacaoPedido pedido : pedidos) {

                if (pedido.getValorPedido() == null) {
                        continue;
                }

                if (pedido.getSeparadores() == null
                        || pedido.getSeparadores().isEmpty()) {
                        continue;
                }

                boolean possuiPercentuais =
                        pedido.getPercentuais() != null
                        && !pedido.getPercentuais().isEmpty();

                if (possuiPercentuais) {

                        for (SeparacaoPedidoPercentual rateio
                                : pedido.getPercentuais()) {

                        if (rateio.getSeparador() == null
                                || rateio.getPercentual() == null) {
                                continue;
                        }

                        BigDecimal valorSeparador =
                                pedido.getValorPedido()
                                        .multiply(
                                                rateio.getPercentual()
                                        )
                                        .divide(
                                                new BigDecimal("100"),
                                                2,
                                                RoundingMode.HALF_UP
                                        );

                        String nome =
                                rateio.getSeparador().getNome();

                        valores.merge(
                                nome,
                                valorSeparador,
                                BigDecimal::add
                        );

                        quantidades.merge(
                                nome,
                                1L,
                                Long::sum
                        );
                        }

                } else {

                        /*
                        * Compatibilidade para pedidos antigos,
                        * que ainda não possuem percentuais salvos.
                        */
                        BigDecimal valorPorSeparador =
                                pedido.getValorPedido()
                                        .divide(
                                                BigDecimal.valueOf(
                                                        pedido.getSeparadores().size()
                                                ),
                                                2,
                                                RoundingMode.HALF_UP
                                        );

                        for (Separador separador
                                : pedido.getSeparadores()) {

                        valores.merge(
                                separador.getNome(),
                                valorPorSeparador,
                                BigDecimal::add
                        );

                        quantidades.merge(
                                separador.getNome(),
                                1L,
                                Long::sum
                        );
                        }
                }
                }

        return valores.entrySet()
                .stream()
                .map(e -> new RankingSeparadorDTO(
                        e.getKey(),
                        e.getValue(),
                        quantidades.get(e.getKey())
                ))
                .sorted((a, b) ->
                        b.getValorTotal()
                                .compareTo(a.getValorTotal()))
                .toList();
        }

        @Override
        public void pausar(Long id) {

                SeparacaoPedido pedido =
                        repository.findById(id)
                                .orElseThrow();

                pedido.setStatus("PAUSADO");
                pedido.setDataPausa(LocalDateTime.now());

                repository.save(pedido);
        }

        @Override
        public void retomar(Long id) {

        SeparacaoPedido pedido =
                repository.findById(id)
                        .orElseThrow();

        long segundosParado =
                Duration.between(
                        pedido.getDataPausa(),
                        LocalDateTime.now()
                ).getSeconds();

        Long segundosAtuais =
        pedido.getSegundosPausados() != null
                ? pedido.getSegundosPausados()
                : 0L;

        pedido.setSegundosPausados(
                segundosAtuais + segundosParado
        );

        pedido.setDataPausa(null);

        pedido.setStatus("EM_ANDAMENTO");

        repository.save(pedido);
        }

        @Override
        public void excluir(Long id) {

                repository.deleteById(id);
        }

        @Override
        public List<SeparacaoPedido> listarPorFiltro(
                String data,
                String cliente,
                Long separadorId,
                String ordenarPor
        ) {

        LocalDateTime inicio =
                LocalDate.parse(data).atStartOfDay();

        LocalDateTime fim =
                LocalDate.parse(data).atTime(23,59,59);

        List<SeparacaoPedido> pedidos =
                repository.findByDataInicioBetween(
                        inicio,
                        fim
                );

        if (cliente != null && !cliente.isBlank()) {

                pedidos = pedidos.stream()
                        .filter(p ->
                                p.getCliente()
                                        .toLowerCase()
                                        .contains(cliente.toLowerCase())
                        )
                        .toList();
        }

        if (separadorId != null) {

                Long finalSeparadorId = separadorId;

                pedidos = pedidos.stream()
                        .filter(p -> p.getSeparadores()
                                .stream()
                                .anyMatch(s ->
                                        s.getId().equals(finalSeparadorId)
                                )
                        )
                        .toList();
                }

        if ("cliente".equals(ordenarPor)) {

                pedidos = pedidos.stream()
                        .sorted((a,b) ->
                                a.getCliente()
                                        .compareToIgnoreCase(
                                                b.getCliente()
                                        ))
                        .toList();
        }

        return pedidos;
        }

        private void aplicarPercentuaisPersonalizados(
                SeparacaoPedido pedido,
                List<Separador> separadores,
                List<Long> percentualSeparadorIds,
                List<BigDecimal> percentuais
        ) {

        if (percentualSeparadorIds == null
                || percentuais == null
                || percentualSeparadorIds.size() != percentuais.size()) {

                throw new RuntimeException(
                        "A quantidade de separadores e percentuais é diferente."
                );
        }

        if (percentualSeparadorIds.size() != separadores.size()) {

                throw new RuntimeException(
                        "Informe um percentual para cada separador."
                );
        }

        Map<Long, Separador> separadoresPorId =
                separadores.stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        Separador::getId,
                                        separador -> separador
                                )
                        );

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < percentuais.size(); i++) {

                Long separadorId =
                        percentualSeparadorIds.get(i);

                BigDecimal percentual =
                        percentuais.get(i);

                if (!separadoresPorId.containsKey(separadorId)) {

                throw new RuntimeException(
                        "Foi informado percentual para um separador que não pertence ao pedido."
                );
                }

                if (percentual == null
                        || percentual.compareTo(BigDecimal.ZERO) < 0
                        || percentual.compareTo(new BigDecimal("100")) > 0) {

                throw new RuntimeException(
                        "Cada percentual deve estar entre 0 e 100."
                );
                }

                total = total.add(percentual);
        }

        if (total.compareTo(new BigDecimal("100.00")) != 0) {

                throw new RuntimeException(
                        "A soma dos percentuais deve ser exatamente 100%."
                );
        }

        if (pedido.getPercentuais() == null) {
                pedido.setPercentuais(new java.util.ArrayList<>());
        }

        Map<Long, SeparacaoPedidoPercentual> percentuaisExistentes =
                pedido.getPercentuais()
                        .stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        percentual ->
                                                percentual.getSeparador().getId(),
                                        percentual -> percentual
                                )
                        );

        java.util.Set<Long> idsRecebidos =
                new java.util.HashSet<>(
                        percentualSeparadorIds
                );

        pedido.getPercentuais().removeIf(
                percentual ->
                        !idsRecebidos.contains(
                                percentual.getSeparador().getId()
                        )
        );

        /*
        * Atualiza os existentes e cria apenas os novos.
        */
        for (int i = 0; i < percentualSeparadorIds.size(); i++) {

                Long separadorId =
                        percentualSeparadorIds.get(i);

                BigDecimal percentualInformado =
                        percentuais.get(i)
                                .setScale(
                                        2,
                                        RoundingMode.HALF_UP
                                );

                SeparacaoPedidoPercentual existente =
                        percentuaisExistentes.get(separadorId);

                if (existente != null) {

                existente.setPercentual(
                        percentualInformado
                );

                } else {

                pedido.getPercentuais().add(
                        SeparacaoPedidoPercentual.builder()
                                .pedido(pedido)
                                .separador(
                                        separadoresPorId.get(
                                                separadorId
                                        )
                                )
                                .percentual(
                                        percentualInformado
                                )
                                .build()
                );
                }
        }
        }

        private void aplicarDivisaoIgual(
                SeparacaoPedido pedido,
                List<Separador> separadores
        ) {

        if (separadores == null || separadores.isEmpty()) {

                throw new RuntimeException(
                        "O pedido deve possuir pelo menos um separador."
                );
        }

        if (pedido.getPercentuais() == null) {
                pedido.setPercentuais(
                        new java.util.ArrayList<>()
                );
        }

        Map<Long, SeparacaoPedidoPercentual> existentes =
                pedido.getPercentuais()
                        .stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        percentual ->
                                                percentual.getSeparador().getId(),
                                        percentual -> percentual
                                )
                        );

        java.util.Set<Long> idsSeparadores =
                separadores.stream()
                        .map(Separador::getId)
                        .collect(
                                java.util.stream.Collectors.toSet()
                        );

        pedido.getPercentuais().removeIf(
                percentual ->
                        !idsSeparadores.contains(
                                percentual.getSeparador().getId()
                        )
        );

        BigDecimal quantidade =
                BigDecimal.valueOf(
                        separadores.size()
                );

        BigDecimal percentualBase =
                new BigDecimal("100.00")
                        .divide(
                                quantidade,
                                2,
                                RoundingMode.DOWN
                        );

        BigDecimal totalDistribuido =
                percentualBase.multiply(
                        BigDecimal.valueOf(
                                separadores.size()
                        )
                );

        BigDecimal diferenca =
                new BigDecimal("100.00")
                        .subtract(totalDistribuido);

        for (int i = 0; i < separadores.size(); i++) {

                Separador separador =
                        separadores.get(i);

                BigDecimal percentual =
                        percentualBase;

                if (i == separadores.size() - 1) {

                percentual =
                        percentual.add(diferenca);
                }

                SeparacaoPedidoPercentual existente =
                        existentes.get(
                                separador.getId()
                        );

                if (existente != null) {

                existente.setPercentual(
                        percentual
                );

                } else {

                pedido.getPercentuais().add(
                        SeparacaoPedidoPercentual.builder()
                                .pedido(pedido)
                                .separador(separador)
                                .percentual(percentual)
                                .build()
                );
                }
        }
        }

        private boolean separadoresForamAlterados(
                        List<Separador> atuais,
                        List<Separador> novos
                ) {

                if (atuais == null) {
                        return true;
                }

                if (atuais.size() != novos.size()) {
                        return true;
                }

                java.util.Set<Long> idsAtuais =
                        atuais.stream()
                                .map(Separador::getId)
                                .collect(
                                        java.util.stream.Collectors.toSet()
                                );

                java.util.Set<Long> idsNovos =
                        novos.stream()
                                .map(Separador::getId)
                                .collect(
                                        java.util.stream.Collectors.toSet()
                                );

                return !idsAtuais.equals(idsNovos);
                }
}