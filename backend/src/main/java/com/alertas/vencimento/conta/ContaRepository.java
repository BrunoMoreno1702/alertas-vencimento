package com.alertas.vencimento.conta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    List<Conta> findByPagaFalse();

    List<Conta> findAllByOrderByVencimentoAsc();
}
