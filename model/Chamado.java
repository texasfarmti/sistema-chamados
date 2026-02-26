package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private String status = "ABERTO";

    private LocalDateTime dataAbertura;

    private LocalDateTime dataFinalizacao;

    private String anexo;;

    @Enumerated(EnumType.STRING)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSolicitacao tipoSolicitacao = TipoSolicitacao.ATENDIMENTO;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    private Usuario tecnico;

    @OneToMany(mappedBy = "chamado", cascade = CascadeType.ALL)
    private List<HistoricoChamado> historicos = new ArrayList<>();

    public Chamado() {}

    @Transient
    private String corStatus;

    public void definirCorPelaEmpresa() {

        if (this.usuario == null || this.usuario.getEmpresa() == null) {
            this.corStatus = "bg-secondary";
            return;
        }

        if (this.usuario.getEmpresa() == Empresa.LOJA) {
            this.corStatus = "bg-danger";   // vermelho
        } else if (this.usuario.getEmpresa() == Empresa.FABRICA) {
            this.corStatus = "bg-primary";  // azul
        }
    }
}