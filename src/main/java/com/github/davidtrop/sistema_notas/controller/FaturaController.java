package com.github.davidtrop.sistema_notas.controller;

import com.github.davidtrop.sistema_notas.dto.FaturaDTO;
import com.github.davidtrop.sistema_notas.service.FaturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/faturas")
public class FaturaController {

    private final FaturaService faturaService;

    public FaturaController(FaturaService faturaService) {
        this.faturaService = faturaService;
    }

    @PostMapping("/lote")
    public ResponseEntity<String> receberLoteFaturas(@Valid @RequestBody List<FaturaDTO> faturas) {
        if (faturas.size() > 100) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body("O lote não pode conter mais de 100 faturas.");
        }
        faturaService.processarLote(faturas);
        return ResponseEntity.accepted().body("Lote de faturas recebido para processamento assíncrono.");
    }
}