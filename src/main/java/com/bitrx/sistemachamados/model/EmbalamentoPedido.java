package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

@Entity
@Table(name = "embalamento_pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmbalamentoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cliente;

    @Column(length = 255)
    private String observacao;

    @ManyToOne
    @JoinColumn(name = "representante_id")
    private Representante representante;

    @ManyToMany
        @JoinTable(
                name = "embalamento_pedido_embaladores",
                joinColumns = @JoinColumn(name = "pedido_id"),
                inverseJoinColumns = @JoinColumn(name = "embalador_id")
        )
        private List<Embalador> embaladores;

        @OneToMany(
                mappedBy = "pedido",
                cascade = CascadeType.ALL,
                orphanRemoval = true,
                fetch = FetchType.EAGER
        )
        @Builder.Default
        private List<EmbalamentoPedidoPercentual> percentuais = new ArrayList<>();

    @Column(precision = 15, scale = 2)
    private BigDecimal valorPedido;

    private LocalDateTime dataInicio;

    private LocalDateTime dataFim;

    private LocalDateTime dataPausa;

    private Long segundosPausados = 0L;

    private String status;

    @Transient
    public String getTempoEmbalamento() {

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
        public BigDecimal getPercentualDoEmbalador(Long embaladorId) {

        if (percentuais == null) {
                return null;
        }

        return percentuais.stream()
                .filter(p ->
                        p.getEmbalador() != null
                        && p.getEmbalador().getId().equals(embaladorId)
                )
                .map(EmbalamentoPedidoPercentual::getPercentual)
                .findFirst()
                .orElse(null);
        }

        @Transient
        public boolean possuiPercentualPersonalizado() {

        return percentuais != null
                && !percentuais.isEmpty();
        }
}
