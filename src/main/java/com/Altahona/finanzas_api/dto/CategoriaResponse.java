package com.Altahona.finanzas_api.dto;

import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class CategoriaResponse {
    private Long id;
    private String nombre;
    private TipoTransaccion tipo;
    private BigDecimal presupuestoMensual;
    private String color;
}

