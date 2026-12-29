package com.Altahona.finanzas_api.repository;

import com.Altahona.finanzas_api.model.Categoria;
import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByUsuarioId(Long usuarioId);
    List<Categoria> findByUsuarioIdAndTipo(Long usuarioId, TipoTransaccion tipo);
    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);
}
