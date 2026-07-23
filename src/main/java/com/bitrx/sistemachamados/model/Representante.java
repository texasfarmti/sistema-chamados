package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "representante")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Representante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private boolean ativo = true;
}