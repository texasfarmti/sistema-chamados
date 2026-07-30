package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.dto.RankingEmbaladorDTO;
import com.bitrx.sistemachamados.model.EmbalamentoPedido;
import com.bitrx.sistemachamados.model.EmbalamentoPedidoPercentual;
import com.bitrx.sistemachamados.model.Embalador;
import com.bitrx.sistemachamados.model.Representante;
import com.bitrx.sistemachamados.repository.EmbalamentoPedidoRepository;
import com.bitrx.sistemachamados.repository.EmbaladorRepository;
import com.bitrx.sistemachamados.repository.RepresentanteRepository;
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
public class EmbalamentoPedidoServiceImpl
        implements EmbalamentoPedidoService {

    private final EmbalamentoPedidoRepository repository;
    private final EmbaladorRepository embaladorRepository;
    private final RepresentanteRepository representanteRepository;

    @Transactional
    @Override
        public void iniciar(
                String cliente,
                String observacao,
                Long representanteId,
                List<Long> embaladorIds,
                BigDecimal valorPedido
        ) {

        List<Embalador> embaladores =
                embaladorRepository.findAllById(embaladorIds);

        if (embaladores.isEmpty()) {
                throw new RuntimeException(
                        "Nenhum embalador encontrado"
                );
        }

        Representante representante = buscarRepresentante(representanteId);

        EmbalamentoPedido pedido =
            EmbalamentoPedido.builder()
                    .cliente(cliente)
                    .observacao(normalizarObservacao(observacao))
                    .representante(representante)
                    .embaladores(embaladores)
                    .dataInicio(LocalDateTime.now())
                    .valorPedido(valorPedido)
                    .status("EM_ANDAMENTO")
                    .build();

                aplicarDivisaoIgual(
                        pedido,
                        embaladores
                );

        repository.save(pedido);
        }

    @Override
    public void finalizar(Long id) {

        EmbalamentoPedido pedido =
                repository.findById(id)
                        .orElseThrow();

        pedido.setDataFim(LocalDateTime.now());

        pedido.setStatus("FINALIZADO");

        repository.save(pedido);
    }

    @Override
    public List<EmbalamentoPedido> listar() {

        return repository.findAll();
    }

    @Override
    public List<Embalador> listarEmbaladores() {

        return embaladorRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Override
    public List<Representante> listarRepresentantes() {

        return representanteRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Override
        public List<EmbalamentoPedido> listarPorData(String data) {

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
        public EmbalamentoPedido buscarPorId(Long id) {

        return repository.findById(id)
                .orElseThrow();
        }

        @Override
        public void atualizarEmbaladores(
                Long pedidoId,
                List<Long> embaladorIds
        ) {

        EmbalamentoPedido pedido =
                repository.findById(pedidoId)
                        .orElseThrow();

        List<Embalador> embaladores =
                embaladorRepository.findAllById(embaladorIds);

        pedido.setEmbaladores(embaladores);

        repository.save(pedido);
        }

        @Transactional
        @Override
        public void atualizarPedido(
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
        ) {

        EmbalamentoPedido pedido = repository.findById(pedidoId)
                .orElseThrow(() ->
                        new RuntimeException("Pedido não encontrado.")
                );

        if ("FINALIZADO".equals(pedido.getStatus())
                && !podeEditarFinalizado) {

                throw new RuntimeException(
                        "Você não possui permissão para editar pedidos finalizados."
                );
        }

        if (embaladorIds == null || embaladorIds.isEmpty()) {
                throw new RuntimeException(
                        "O pedido deve possuir pelo menos um embalador."
                );
        }

        List<Embalador> embaladores =
                embaladorRepository.findAllById(embaladorIds);

        if (embaladores.size() != embaladorIds.size()) {
                throw new RuntimeException(
                        "Um ou mais embaladores informados não foram encontrados."
                );
        }

        boolean embaladoresForamAlterados =
                embaladoresForamAlterados(
                        pedido.getEmbaladores(),
                        embaladores
                );

        pedido.setCliente(cliente);
        pedido.setObservacao(normalizarObservacao(observacao));
        pedido.setRepresentante(buscarRepresentante(representanteId));
        pedido.setValorPedido(valorPedido);
        pedido.setEmbaladores(embaladores);

        if (podeAlterarPercentuais
                && percentualEmbaladorIds != null
                && percentuais != null
                && !percentuais.isEmpty()) {

                aplicarPercentuaisPersonalizados(
                        pedido,
                        embaladores,
                        percentualEmbaladorIds,
                        percentuais
                );

        } else if (embaladoresForamAlterados
                || pedido.getPercentuais() == null
                || pedido.getPercentuais().isEmpty()) {

                aplicarDivisaoIgual(
                        pedido,
                        embaladores
                );
        }

        repository.save(pedido);
        }

        @Override
        public List<RankingEmbaladorDTO> gerarRanking(
                String dataInicio,
                String dataFim,
                Long representanteId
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

        List<EmbalamentoPedido> pedidos =
                repository.findByDataInicioBetween(
                        inicio,
                        fim
                );

        if (representanteId != null) {
                pedidos = pedidos.stream()
                        .filter(pedido ->
                                pedido.getRepresentante() != null
                                && representanteId.equals(
                                        pedido.getRepresentante().getId()
                                )
                        )
                        .toList();
        }

        Map<String, BigDecimal> valores =
                new HashMap<>();

        Map<String, Long> quantidades =
                new HashMap<>();

        for (EmbalamentoPedido pedido : pedidos) {

                if (pedido.getValorPedido() == null) {
                        continue;
                }

                if (pedido.getEmbaladores() == null
                        || pedido.getEmbaladores().isEmpty()) {
                        continue;
                }

                boolean possuiPercentuais =
                        pedido.getPercentuais() != null
                        && !pedido.getPercentuais().isEmpty();

                if (possuiPercentuais) {

                        for (EmbalamentoPedidoPercentual rateio
                                : pedido.getPercentuais()) {

                        if (rateio.getEmbalador() == null
                                || rateio.getPercentual() == null) {
                                continue;
                        }

                        BigDecimal valorEmbalador =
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
                                rateio.getEmbalador().getNome();

                        valores.merge(
                                nome,
                                valorEmbalador,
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
                        BigDecimal valorPorEmbalador =
                                pedido.getValorPedido()
                                        .divide(
                                                BigDecimal.valueOf(
                                                        pedido.getEmbaladores().size()
                                                ),
                                                2,
                                                RoundingMode.HALF_UP
                                        );

                        for (Embalador embalador
                                : pedido.getEmbaladores()) {

                        valores.merge(
                                embalador.getNome(),
                                valorPorEmbalador,
                                BigDecimal::add
                        );

                        quantidades.merge(
                                embalador.getNome(),
                                1L,
                                Long::sum
                        );
                        }
                }
                }

        return valores.entrySet()
                .stream()
                .map(e -> new RankingEmbaladorDTO(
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

                EmbalamentoPedido pedido =
                        repository.findById(id)
                                .orElseThrow();

                pedido.setStatus("PAUSADO");
                pedido.setDataPausa(LocalDateTime.now());

                repository.save(pedido);
        }

        @Override
        public void retomar(Long id) {

        EmbalamentoPedido pedido =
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
        public List<EmbalamentoPedido> listarPorFiltro(
                String data,
                String cliente,
                Long embaladorId,
                Long representanteId,
                String ordenarPor
        ) {

        LocalDateTime inicio =
                LocalDate.parse(data).atStartOfDay();

        LocalDateTime fim =
                LocalDate.parse(data).atTime(23,59,59);

        List<EmbalamentoPedido> pedidos =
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

        if (embaladorId != null) {

                Long finalEmbaladorId = embaladorId;

                pedidos = pedidos.stream()
                        .filter(p -> p.getEmbaladores()
                                .stream()
                                .anyMatch(e ->
                                        e.getId().equals(finalEmbaladorId)
                                )
                        )
                        .toList();
                }

        if (representanteId != null) {

                pedidos = pedidos.stream()
                        .filter(p -> p.getRepresentante() != null
                                && representanteId.equals(
                                        p.getRepresentante().getId()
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

        private String normalizarObservacao(String observacao) {

                if (observacao == null || observacao.isBlank()) {
                        return null;
                }

                String observacaoNormalizada = observacao.trim();

                if (observacaoNormalizada.length() > 255) {
                        throw new RuntimeException(
                                "A observação deve possuir no máximo 255 caracteres."
                        );
                }

                return observacaoNormalizada;
        }

        private Representante buscarRepresentante(Long representanteId) {

                if (representanteId == null) {
                        throw new RuntimeException(
                                "O representante do pedido deve ser informado."
                        );
                }

                Representante representante = representanteRepository
                        .findById(representanteId)
                        .orElseThrow(() -> new RuntimeException(
                                "Representante não encontrado."
                        ));

                if (!representante.isAtivo()) {
                        throw new RuntimeException(
                                "O representante informado está inativo."
                        );
                }

                return representante;
        }

        private void aplicarPercentuaisPersonalizados(
                EmbalamentoPedido pedido,
                List<Embalador> embaladores,
                List<Long> percentualEmbaladorIds,
                List<BigDecimal> percentuais
        ) {

        if (percentualEmbaladorIds == null
                || percentuais == null
                || percentualEmbaladorIds.size() != percentuais.size()) {

                throw new RuntimeException(
                        "A quantidade de embaladores e percentuais é diferente."
                );
        }

        if (percentualEmbaladorIds.size() != embaladores.size()) {

                throw new RuntimeException(
                        "Informe um percentual para cada embalador."
                );
        }

        Map<Long, Embalador> embaladoresPorId =
                embaladores.stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        Embalador::getId,
                                        embalador -> embalador
                                )
                        );

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < percentuais.size(); i++) {

                Long embaladorId =
                        percentualEmbaladorIds.get(i);

                BigDecimal percentual =
                        percentuais.get(i);

                if (!embaladoresPorId.containsKey(embaladorId)) {

                throw new RuntimeException(
                        "Foi informado percentual para um embalador que não pertence ao pedido."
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

        Map<Long, EmbalamentoPedidoPercentual> percentuaisExistentes =
                pedido.getPercentuais()
                        .stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        percentual ->
                                                percentual.getEmbalador().getId(),
                                        percentual -> percentual
                                )
                        );

        java.util.Set<Long> idsRecebidos =
                new java.util.HashSet<>(
                        percentualEmbaladorIds
                );

        pedido.getPercentuais().removeIf(
                percentual ->
                        !idsRecebidos.contains(
                                percentual.getEmbalador().getId()
                        )
        );

        /*
        * Atualiza os existentes e cria apenas os novos.
        */
        for (int i = 0; i < percentualEmbaladorIds.size(); i++) {

                Long embaladorId =
                        percentualEmbaladorIds.get(i);

                BigDecimal percentualInformado =
                        percentuais.get(i)
                                .setScale(
                                        2,
                                        RoundingMode.HALF_UP
                                );

                EmbalamentoPedidoPercentual existente =
                        percentuaisExistentes.get(embaladorId);

                if (existente != null) {

                existente.setPercentual(
                        percentualInformado
                );

                } else {

                pedido.getPercentuais().add(
                        EmbalamentoPedidoPercentual.builder()
                                .pedido(pedido)
                                .embalador(
                                        embaladoresPorId.get(
                                                embaladorId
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
                EmbalamentoPedido pedido,
                List<Embalador> embaladores
        ) {

        if (embaladores == null || embaladores.isEmpty()) {

                throw new RuntimeException(
                        "O pedido deve possuir pelo menos um embalador."
                );
        }

        if (pedido.getPercentuais() == null) {
                pedido.setPercentuais(
                        new java.util.ArrayList<>()
                );
        }

        Map<Long, EmbalamentoPedidoPercentual> existentes =
                pedido.getPercentuais()
                        .stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        percentual ->
                                                percentual.getEmbalador().getId(),
                                        percentual -> percentual
                                )
                        );

        java.util.Set<Long> idsEmbaladores =
                embaladores.stream()
                        .map(Embalador::getId)
                        .collect(
                                java.util.stream.Collectors.toSet()
                        );

        pedido.getPercentuais().removeIf(
                percentual ->
                        !idsEmbaladores.contains(
                                percentual.getEmbalador().getId()
                        )
        );

        BigDecimal quantidade =
                BigDecimal.valueOf(
                        embaladores.size()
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
                                embaladores.size()
                        )
                );

        BigDecimal diferenca =
                new BigDecimal("100.00")
                        .subtract(totalDistribuido);

        for (int i = 0; i < embaladores.size(); i++) {

                Embalador embalador =
                        embaladores.get(i);

                BigDecimal percentual =
                        percentualBase;

                if (i == embaladores.size() - 1) {

                percentual =
                        percentual.add(diferenca);
                }

                EmbalamentoPedidoPercentual existente =
                        existentes.get(
                                embalador.getId()
                        );

                if (existente != null) {

                existente.setPercentual(
                        percentual
                );

                } else {

                pedido.getPercentuais().add(
                        EmbalamentoPedidoPercentual.builder()
                                .pedido(pedido)
                                .embalador(embalador)
                                .percentual(percentual)
                                .build()
                );
                }
        }
        }

        private boolean embaladoresForamAlterados(
                        List<Embalador> atuais,
                        List<Embalador> novos
                ) {

                if (atuais == null) {
                        return true;
                }

                if (atuais.size() != novos.size()) {
                        return true;
                }

                java.util.Set<Long> idsAtuais =
                        atuais.stream()
                                .map(Embalador::getId)
                                .collect(
                                        java.util.stream.Collectors.toSet()
                                );

                java.util.Set<Long> idsNovos =
                        novos.stream()
                                .map(Embalador::getId)
                                .collect(
                                        java.util.stream.Collectors.toSet()
                                );

                return !idsAtuais.equals(idsNovos);
                }
}
