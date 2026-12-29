package com.Altahona.finanzas_api.repository;

import com.Altahona.finanzas_api.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    List<Transaccion> findByCuentaUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Transaccion> findByCuentaIdAndCuentaUsuarioIdOrderByFechaDesc(Long cuentaId, Long usuarioId);
    List<Transaccion> findByCuentaUsuarioIdAndFechaBetweenOrderByFechaDesc(Long usuarioId, LocalDate inicio, LocalDate fin);
    Optional<Transaccion> findByIdAndCuentaUsuarioId(Long id, Long usuarioId);
}

