package com.alertas.vencimento.conta;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    private BigDecimal valor;

    private LocalDate vencimento;

    private boolean paga;

    @Column(name = "forcar_erro")
    private boolean forcarErro;

    protected Conta() {
        // exigido pelo JPA
    }

    public Conta(Long id, String descricao, BigDecimal valor, LocalDate vencimento, boolean paga, boolean forcarErro) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.vencimento = vencimento;
        this.paga = paga;
        this.forcarErro = forcarErro;
    }

    public StatusConta status(LocalDate hoje) {
        return StatusConta.calcular(paga, vencimento, hoje);
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }

    public boolean isPaga() {
        return paga;
    }

    public boolean isForcarErro() {
        return forcarErro;
    }

    public void setForcarErro(boolean forcarErro) {
        this.forcarErro = forcarErro;
    }
}
