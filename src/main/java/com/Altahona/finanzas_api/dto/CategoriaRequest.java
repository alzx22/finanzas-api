package com.Altahona.finanzas_api.dto;

import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CategoriaRequest {
    @NotBlank(message = "El nombre de la categoría es obligatorio")
    private String nombre;

    @NotNull(message = "El tipo (INGRESO o EGRESO) es obligatorio")
    private TipoTransaccion tipo;

    private BigDecimal presupuestoMensual;
    private String color;
}
