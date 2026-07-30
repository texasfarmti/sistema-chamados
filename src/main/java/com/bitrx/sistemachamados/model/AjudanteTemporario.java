package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ajudantes_temporarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AjudanteTemporario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Builder.Default
    private boolean ativo = true;

    @OneToOne(optional = false)
    @JoinColumn(name = "embalador_id", nullable = false, unique = true)
    private Embalador embalador;
}
