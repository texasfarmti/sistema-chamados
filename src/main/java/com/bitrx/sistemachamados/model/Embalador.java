package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "embaladores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Embalador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private boolean ativo = true;
}