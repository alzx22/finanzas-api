package com.Altahona.finanzas_api.controller;

import com.Altahona.finanzas_api.dto.AnalisisIaResponse;
import com.Altahona.finanzas_api.service.IaFinancieraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ia")
@RequiredArgsConstructor
public class IaController {

    private final IaFinancieraService iaFinancieraService;

    @PostMapping("/analizar")
    public ResponseEntity<AnalisisIaResponse> analizarFinanzas() {
        return ResponseEntity.ok(iaFinancieraService.analizarGastosMesActual());
    }
}
