package com.alertas.vencimento.conta;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final ContaRepository contaRepository;
    private final Clock clock;

    public ContaController(ContaRepository contaRepository, Clock clock) {
        this.contaRepository = contaRepository;
        this.clock = clock;
    }

    @GetMapping
    public List<ContaResponse> listar() {
        LocalDate hoje = LocalDate.now(clock);
        return contaRepository.findAllByOrderByVencimentoAsc().stream()
                .map(conta -> ContaResponse.de(conta, hoje))
                .toList();
    }
}
