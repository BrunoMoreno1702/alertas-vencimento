package com.alertas.vencimento.falha;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FalhaRepository extends JpaRepository<FalhaProcessamento, Long> {

    List<FalhaProcessamento> findByStatusOrderByCriadaEmDesc(StatusFalha status);

    boolean existsByPayloadAndStatus(String payload, StatusFalha status);
}
