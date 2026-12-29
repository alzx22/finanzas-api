package com.Altahona.finanzas_api.dto;

import com.Altahona.finanzas_api.model.enums.TipoCuenta;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class CuentaResponse {
    private Long id;
    private String nombre;
    private TipoCuenta tipo;
    private BigDecimal saldo;
}

