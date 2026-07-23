package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

@Entity
@Table(name = "separacao_pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparacaoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cliente;

    @ManyToMany
        @JoinTable(
                name = "separacao_pedido_separadores",
                joinColumns = @JoinColumn(name = "pedido_id"),
                inverseJoinColumns = @JoinColumn(name = "separador_id")
        )
        private List<Separador> separadores;

        @OneToMany(
                mappedBy = "pedido",
                cascade = CascadeType.ALL,
                orphanRemoval = true,
                fetch = FetchType.EAGER
        )
        @Builder.Default
        private List<SeparacaoPedidoPercentual> percentuais = new ArrayList<>();

    @Column(precision = 15, scale = 2)
    private BigDecimal valorPedido;

    private LocalDateTime dataInicio;

    private LocalDateTime dataFim;

    private LocalDateTime dataPausa;

    private Long segundosPausados = 0L;

    private String status;

    @Transient
    public String getTempoSeparacao() {

        LocalDateTime fimCalculo =
                dataFim != null
                        ? dataFim
                        : LocalDateTime.now();

        long segundosTotais =
                Duration.between(
                        dataInicio,
                        fimCalculo
                ).getSeconds();

        segundosTotais -=
                segundosPausados != null
                        ? segundosPausados
                        : 0;

        long horas =
                segundosTotais / 3600;

        long minutos =
                (segundosTotais % 3600) / 60;

        return String.format(
                "%02dh %02dm",
                horas,
                minutos
        );
    }

    @Transient
        public BigDecimal getPercentualDoSeparador(Long separadorId) {

        if (percentuais == null) {
                return null;
        }

        return percentuais.stream()
                .filter(p ->
                        p.getSeparador() != null
                        && p.getSeparador().getId().equals(separadorId)
                )
                .map(SeparacaoPedidoPercentual::getPercentual)
                .findFirst()
                .orElse(null);
        }

        @Transient
        public boolean possuiPercentualPersonalizado() {

        return percentuais != null
                && !percentuais.isEmpty();
        }
}