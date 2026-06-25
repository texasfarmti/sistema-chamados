package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class HistoricoChamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricaoAlteracao;

    @ManyToOne
    private Usuario usuario;

    @ManyToOne
    private Chamado chamado;

    @Column(nullable = false)
    private LocalDateTime dataAlteracao;

    @PrePersist
    public void prePersist() {
        if (this.dataAlteracao == null) {
            this.dataAlteracao = LocalDateTime.now();
        }
    }

}
