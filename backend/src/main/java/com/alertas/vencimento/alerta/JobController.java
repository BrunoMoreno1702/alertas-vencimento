package com.alertas.vencimento.alerta;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final VerificadorVencimentos verificador;

    public JobController(VerificadorVencimentos verificador) {
        this.verificador = verificador;
    }

    /** Dispara na hora o mesmo job que roda todo dia às 8h (útil para a demo). */
    @PostMapping("/verificar-vencimentos")
    public VerificacaoResponse verificarVencimentos() {
        return new VerificacaoResponse(verificador.verificar());
    }

    public record VerificacaoResponse(int mensagensPublicadas) {
    }
}
