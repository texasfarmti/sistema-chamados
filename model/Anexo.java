package com.bitrx.sistemachamados.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Anexo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeArquivo;

    @ManyToOne
    @JoinColumn(name = "chamado_id")
    private Chamado chamado;
}
