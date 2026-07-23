package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "separacao_pedido_percentuais",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_pedido_separador_percentual",
                        columnNames = {"pedido_id", "separador_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeparacaoPedidoPercentual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private SeparacaoPedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "separador_id", nullable = false)
    private Separador separador;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentual;
}