package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;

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

    @Column(precision = 15, scale = 2)
    private BigDecimal valorPedido;

    private LocalDateTime dataInicio;

    private LocalDateTime dataFim;

    private String status;
}