package com.bitrx.sistemachamados.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class RankingEmbaladorDTO {

    private String nome;

    private BigDecimal valorTotal;

    private Long quantidadePedidos;
}