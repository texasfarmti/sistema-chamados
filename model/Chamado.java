package com.bitrx.sistemachamados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

@Slf4j
@Getter
@Setter
@Entity
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tipo_atendimento_id")
    private TipoAtendimento tipoAtendimento;

    @Column(length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusChamado status = StatusChamado.ABERTO;

    private LocalDateTime dataAbertura;

    private LocalDateTime dataFinalizacao;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime dataPrevisao;

    @OneToMany(mappedBy = "chamado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Anexo> anexos = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String andamentoDescricao;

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

    @Transient
    private String corPrioridade;

    @Column(columnDefinition = "TEXT")
    private String solucao;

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

    public void definirCorPelaPrioridade() {

        if (this.prioridade == null) {
            this.corPrioridade = "bg-secondary";
            return;
        }

        if (this.prioridade == Prioridade.ALTA) {
            this.corPrioridade = "bg-danger";     // vermelho
        }
        else if (this.prioridade == Prioridade.MEDIA) {
            this.corPrioridade = "bg-warning";    // amarelo
        }
        else if (this.prioridade == Prioridade.BAIXA) {
            this.corPrioridade = "bg-success";    // verde
        }
    }
}