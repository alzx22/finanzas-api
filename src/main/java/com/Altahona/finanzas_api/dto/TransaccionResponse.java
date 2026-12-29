package com.Altahona.finanzas_api.dto;

import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class TransaccionResponse {
    private Long id;
    private BigDecimal monto;
    private TipoTransaccion tipo;
    private String descripcion;
    private LocalDate fecha;
    private Long cuentaId;
    private String cuentaNombre;
    private Long categoriaId;
    private String categoriaNombre;
    private String categoriaColor;
}

