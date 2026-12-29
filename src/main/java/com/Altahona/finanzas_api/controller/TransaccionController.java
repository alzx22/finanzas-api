package com.Altahona.finanzas_api.controller;

import com.Altahona.finanzas_api.dto.ResumenMensualResponse;
import com.Altahona.finanzas_api.dto.TransaccionRequest;
import com.Altahona.finanzas_api.dto.TransaccionResponse;
import com.Altahona.finanzas_api.service.TransaccionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transacciones")
@RequiredArgsConstructor
public class TransaccionController {

    private final TransaccionService transaccionService;

    @GetMapping
    public ResponseEntity<List<TransaccionResponse>> listar() {
        return ResponseEntity.ok(transaccionService.listarTransacciones());
    }

    @PostMapping
    public ResponseEntity<TransaccionResponse> registrar(@Valid @RequestBody TransaccionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transaccionService.registrarTransaccion(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        transaccionService.eliminarTransaccion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenMensualResponse> resumenMensual(
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes
    ) {
        LocalDate hoy = LocalDate.now();
        int anioConsulta = (anio != null) ? anio : hoy.getYear();
        int mesConsulta = (mes != null) ? mes : hoy.getMonthValue();
        return ResponseEntity.ok(transaccionService.obtenerResumenMensual(anioConsulta, mesConsulta));
    }
}
