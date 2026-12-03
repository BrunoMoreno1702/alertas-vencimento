package com.alertas.vencimento.falha;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/falhas")
public class FalhaController {

    private final FalhaService falhaService;

    public FalhaController(FalhaService falhaService) {
        this.falhaService = falhaService;
    }

    /** Lista só as falhas pendentes. */
    @GetMapping
    public List<FalhaProcessamento> listar() {
        return falhaService.listarPendentes();
    }

    @PostMapping("/{id}/reprocessar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reprocessar(@PathVariable Long id) throws JsonProcessingException {
        falhaService.reprocessar(id);
    }
}
