package com.Altahona.finanzas_api.service;

import com.Altahona.finanzas_api.dto.ResumenMensualResponse;
import com.Altahona.finanzas_api.dto.TransaccionRequest;
import com.Altahona.finanzas_api.dto.TransaccionResponse;
import com.Altahona.finanzas_api.model.Categoria;
import com.Altahona.finanzas_api.model.Cuenta;
import com.Altahona.finanzas_api.model.Transaccion;
import com.Altahona.finanzas_api.model.Usuario;
import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import com.Altahona.finanzas_api.repository.CategoriaRepository;
import com.Altahona.finanzas_api.repository.CuentaRepository;
import com.Altahona.finanzas_api.repository.TransaccionRepository;
import com.Altahona.finanzas_api.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final CuentaRepository cuentaRepository;
    private final CategoriaRepository categoriaRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public List<TransaccionResponse> listarTransacciones() {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        return transaccionRepository.findByCuentaUsuarioIdOrderByFechaDesc(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TransaccionResponse registrarTransaccion(TransaccionRequest request) {
        Usuario usuario = authenticatedUserService.getCurrentUser();

        Cuenta cuenta = cuentaRepository.findByIdAndUsuarioId(request.getCuentaId(), usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada o no autorizada"));

        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(request.getCategoriaId(), usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada o no autorizada"));

        if (categoria.getTipo() != request.getTipo()) {
            throw new IllegalArgumentException("El tipo de la transacción no coincide con el tipo de la categoría");
        }

        // Actualizar saldo de la cuenta
        if (request.getTipo() == TipoTransaccion.INGRESO) {
            cuenta.setSaldo(cuenta.getSaldo().add(request.getMonto()));
        } else {
            cuenta.setSaldo(cuenta.getSaldo().subtract(request.getMonto()));
        }
        cuentaRepository.save(cuenta);

        Transaccion transaccion = Transaccion.builder()
                .monto(request.getMonto())
                .tipo(request.getTipo())
                .descripcion(request.getDescripcion())
                .fecha(request.getFecha())
                .cuenta(cuenta)
                .categoria(categoria)
                .build();

        return toResponse(transaccionRepository.save(transaccion));
    }

    @Transactional
    public void eliminarTransaccion(Long id) {
        Usuario usuario = authenticatedUserService.getCurrentUser();

        Transaccion transaccion = transaccionRepository.findByIdAndCuentaUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Transacción no encontrada o no autorizada"));

        // Revertir el efecto en el saldo de la cuenta
        Cuenta cuenta = transaccion.getCuenta();
        if (transaccion.getTipo() == TipoTransaccion.INGRESO) {
            cuenta.setSaldo(cuenta.getSaldo().subtract(transaccion.getMonto()));
        } else {
            cuenta.setSaldo(cuenta.getSaldo().add(transaccion.getMonto()));
        }
        cuentaRepository.save(cuenta);

        transaccionRepository.delete(transaccion);
    }

    public ResumenMensualResponse obtenerResumenMensual(int anio, int mes) {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDate inicio = yearMonth.atDay(1);
        LocalDate fin = yearMonth.atEndOfMonth();

        List<Cuenta> cuentas = cuentaRepository.findByUsuarioId(usuario.getId());
        BigDecimal saldoTotal = cuentas.stream()
                .map(Cuenta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Transaccion> transaccionesMes = transaccionRepository
                .findByCuentaUsuarioIdAndFechaBetweenOrderByFechaDesc(usuario.getId(), inicio, fin);

        BigDecimal totalIngresos = transaccionesMes.stream()
                .filter(t -> t.getTipo() == TipoTransaccion.INGRESO)
                .map(Transaccion::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalEgresos = transaccionesMes.stream()
                .filter(t -> t.getTipo() == TipoTransaccion.EGRESO)
                .map(Transaccion::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Categoria, BigDecimal> agrupadoPorCategoria = transaccionesMes.stream()
                .filter(t -> t.getTipo() == TipoTransaccion.EGRESO)
                .collect(Collectors.groupingBy(
                        Transaccion::getCategoria,
                        Collectors.reducing(BigDecimal.ZERO, Transaccion::getMonto, BigDecimal::add)
                ));

        List<ResumenMensualResponse.GastoPorCategoriaDto> gastosPorCategoria = agrupadoPorCategoria.entrySet().stream()
                .map(entry -> {
                    Categoria cat = entry.getKey();
                    BigDecimal gastado = entry.getValue();
                    boolean superado = cat.getPresupuestoMensual() != null
                            && gastado.compareTo(cat.getPresupuestoMensual()) > 0;

                    return ResumenMensualResponse.GastoPorCategoriaDto.builder()
                            .categoriaId(cat.getId())
                            .categoriaNombre(cat.getNombre())
                            .color(cat.getColor())
                            .totalGastado(gastado)
                            .presupuestoMensual(cat.getPresupuestoMensual())
                            .presupuestoSuperado(superado)
                            .build();
                })
                .toList();

        return ResumenMensualResponse.builder()
                .saldoTotalCuentas(saldoTotal)
                .totalIngresosMes(totalIngresos)
                .totalEgresosMes(totalEgresos)
                .balanceMes(totalIngresos.subtract(totalEgresos))
                .gastosPorCategoria(gastosPorCategoria)
                .build();
    }

    private TransaccionResponse toResponse(Transaccion t) {
        return TransaccionResponse.builder()
                .id(t.getId())
                .monto(t.getMonto())
                .tipo(t.getTipo())
                .descripcion(t.getDescripcion())
                .fecha(t.getFecha())
                .cuentaId(t.getCuenta().getId())
                .cuentaNombre(t.getCuenta().getNombre())
                .categoriaId(t.getCategoria().getId())
                .categoriaNombre(t.getCategoria().getNombre())
                .categoriaColor(t.getCategoria().getColor())
                .build();
    }
}

