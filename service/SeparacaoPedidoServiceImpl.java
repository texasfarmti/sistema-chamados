package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.dto.RankingSeparadorDTO;
import com.bitrx.sistemachamados.model.SeparacaoPedido;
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

@Service
@RequiredArgsConstructor
public class SeparacaoPedidoServiceImpl
        implements SeparacaoPedidoService {

    private final SeparacaoPedidoRepository repository;
    private final SeparadorRepository separadorRepository;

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

        repository.save(
                SeparacaoPedido.builder()
                        .cliente(cliente)
                        .separadores(separadores)
                        .dataInicio(LocalDateTime.now())
                        .valorPedido(valorPedido)
                        .status("EM_ANDAMENTO")
                        .build()
        );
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

        @Override
        public void atualizarPedido(
                Long pedidoId,
                String cliente,
                BigDecimal valorPedido,
                List<Long> separadorIds,
                boolean podeEditarFinalizado
        ) {

        SeparacaoPedido pedido =
                repository.findById(pedidoId)
                        .orElseThrow();

        if ("FINALIZADO".equals(pedido.getStatus())
                && !podeEditarFinalizado) {

                throw new RuntimeException(
                        "Você não possui permissão para editar pedidos finalizados."
                );
        }

        List<Separador> separadores =
                separadorRepository.findAllById(separadorIds);

        pedido.setCliente(cliente);
        pedido.setValorPedido(valorPedido);
        pedido.setSeparadores(separadores);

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

                if (pedido.getValorPedido() == null)
                continue;

                if (pedido.getSeparadores() == null
                        || pedido.getSeparadores().isEmpty())
                continue;

                BigDecimal valorPorSeparador =
                        pedido.getValorPedido()
                                .divide(
                                        BigDecimal.valueOf(
                                                pedido.getSeparadores().size()
                                        ),
                                        2,
                                        RoundingMode.HALF_UP
                                );

                for (Separador separador : pedido.getSeparadores()) {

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
}