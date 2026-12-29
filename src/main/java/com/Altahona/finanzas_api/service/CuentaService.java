package com.Altahona.finanzas_api.service;

import com.Altahona.finanzas_api.dto.CuentaRequest;
import com.Altahona.finanzas_api.dto.CuentaResponse;
import com.Altahona.finanzas_api.model.Cuenta;
import com.Altahona.finanzas_api.model.Usuario;
import com.Altahona.finanzas_api.repository.CuentaRepository;
import com.Altahona.finanzas_api.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public List<CuentaResponse> listarCuentas() {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        return cuentaRepository.findByUsuarioId(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CuentaResponse crearCuenta(CuentaRequest request) {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        Cuenta cuenta = Cuenta.builder()
                .nombre(request.getNombre())
                .tipo(request.getTipo())
                .saldo(request.getSaldoInicial() != null ? request.getSaldoInicial() : BigDecimal.ZERO)
                .usuario(usuario)
                .build();

        return toResponse(cuentaRepository.save(cuenta));
    }

    public void eliminarCuenta(Long id) {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        Cuenta cuenta = cuentaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada o no autorizada"));
        cuentaRepository.delete(cuenta);
    }

    private CuentaResponse toResponse(Cuenta cuenta) {
        return CuentaResponse.builder()
                .id(cuenta.getId())
                .nombre(cuenta.getNombre())
                .tipo(cuenta.getTipo())
                .saldo(cuenta.getSaldo())
                .build();
    }
}

