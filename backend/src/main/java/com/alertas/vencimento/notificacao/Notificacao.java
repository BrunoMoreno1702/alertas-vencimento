package com.alertas.vencimento.notificacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conta_id")
    private Long contaId;

    @Column(name = "data_referencia")
    private LocalDate dataReferencia;

    private String mensagem;

    @Column(name = "criada_em")
    private LocalDateTime criadaEm;

    protected Notificacao() {
        // exigido pelo JPA
    }

    public Notificacao(Long contaId, LocalDate dataReferencia, String mensagem, LocalDateTime criadaEm) {
        this.contaId = contaId;
        this.dataReferencia = dataReferencia;
        this.mensagem = mensagem;
        this.criadaEm = criadaEm;
    }

    public Long getId() {
        return id;
    }

    public Long getContaId() {
        return contaId;
    }

    public LocalDate getDataReferencia() {
        return dataReferencia;
    }

    public String getMensagem() {
        return mensagem;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
