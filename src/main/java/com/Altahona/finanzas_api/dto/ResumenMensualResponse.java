package com.Altahona.finanzas_api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ResumenMensualResponse {
    private BigDecimal saldoTotalCuentas;
    private BigDecimal totalIngresosMes;
    private BigDecimal totalEgresosMes;
    private BigDecimal balanceMes;
    private List<GastoPorCategoriaDto> gastosPorCategoria;

    @Data
    @Builder
    public static class GastoPorCategoriaDto {
        private Long categoriaId;
        private String categoriaNombre;
        private String color;
        private BigDecimal totalGastado;
        private BigDecimal presupuestoMensual;
        private boolean presupuestoSuperado;
    }
}

