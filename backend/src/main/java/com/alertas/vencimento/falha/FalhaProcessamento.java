package com.alertas.vencimento.falha;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "falha_processamento")
public class FalhaProcessamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conta_id")
    private Long contaId;

    /** JSON da mensagem original, para poder publicar de novo. */
    private String payload;

    private String erro;

    @Enumerated(EnumType.STRING)
    private StatusFalha status;

    @Column(name = "criada_em")
    private LocalDateTime criadaEm;

    protected FalhaProcessamento() {
        // exigido pelo JPA
    }

    public FalhaProcessamento(Long contaId, String payload, String erro, LocalDateTime criadaEm) {
        this.contaId = contaId;
        this.payload = payload;
        this.erro = erro;
        this.status = StatusFalha.PENDENTE;
        this.criadaEm = criadaEm;
    }

    public void marcarReprocessada() {
        this.status = StatusFalha.REPROCESSADA;
    }

    public Long getId() {
        return id;
    }

    public Long getContaId() {
        return contaId;
    }

    public String getPayload() {
        return payload;
    }

    public String getErro() {
        return erro;
    }

    public StatusFalha getStatus() {
        return status;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
