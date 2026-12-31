package com.Altahona.finanzas_api.service;

import com.Altahona.finanzas_api.dto.AnalisisIaResponse;
import com.Altahona.finanzas_api.dto.ResumenMensualResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IaFinancieraService {

    private final TransaccionService transaccionService;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public AnalisisIaResponse analizarGastosMesActual() {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("TU_API_KEY_AQUI")) {
            throw new IllegalArgumentException("La API Key de Gemini no está configurada en el servidor.");
        }

        LocalDate hoy = LocalDate.now();
        ResumenMensualResponse resumen = transaccionService.obtenerResumenMensual(hoy.getYear(), hoy.getMonthValue());

        String prompt = construirPrompt(resumen);

        // Estructura JSON requerida por la API de Gemini
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                )
        );

        RestClient restClient = RestClient.create();

        try {
            Map<?, ?> response = restClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            String textoRespuesta = extraerTextoDeRespuesta(response);
            return AnalisisIaResponse.builder()
                    .diagnostico(textoRespuesta)
                    .build();

        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo conectar con el servicio de IA: " + e.getMessage());
        }
    }

    private String construirPrompt(ResumenMensualResponse resumen) {
        StringBuilder sb = new StringBuilder();
        sb.append("Eres un asesor financiero personal experto en Colombia. ");
        sb.append("Analiza el siguiente resumen financiero del mes actual (valores en pesos colombianos COP) y da un diagnóstico claro y 3 recomendaciones prácticas y concretas de ahorro. ");
        sb.append("Usa un tono profesional, cercano y directo, sin formato markdown complejo (solo texto limpio con viñetas simples).\n\n");
        sb.append("- Saldo total en cuentas: $").append(resumen.getSaldoTotalCuentas()).append("\n");
        sb.append("- Total ingresos del mes: $").append(resumen.getTotalIngresosMes()).append("\n");
        sb.append("- Total egresos del mes: $").append(resumen.getTotalEgresosMes()).append("\n");
        sb.append("- Balance del mes: $").append(resumen.getBalanceMes()).append("\n");
        sb.append("- Detalle de gastos por categoría:\n");

        if (resumen.getGastosPorCategoria().isEmpty()) {
            sb.append("  * Aún no hay egresos registrados este mes.\n");
        } else {
            for (var cat : resumen.getGastosPorCategoria()) {
                sb.append("  * ").append(cat.getCategoriaNombre())
                        .append(": gastado $").append(cat.getTotalGastado());
                if (cat.getPresupuestoMensual() != null) {
                    sb.append(" (presupuesto: $").append(cat.getPresupuestoMensual())
                            .append(cat.isPresupuestoSuperado() ? " - SUPERADO)" : " - dentro del límite)");
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private String extraerTextoDeRespuesta(Map<?, ?> response) {
        if (response == null || !response.containsKey("candidates")) {
            return "No se recibió respuesta del asistente.";
        }
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        if (candidates.isEmpty()) return "Sin sugerencias disponibles.";

        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        return parts.get(0).get("text").toString();
    }
}
