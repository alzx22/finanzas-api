package com.Altahona.finanzas_api.service;

import com.Altahona.finanzas_api.dto.CategoriaRequest;
import com.Altahona.finanzas_api.dto.CategoriaResponse;
import com.Altahona.finanzas_api.model.Categoria;
import com.Altahona.finanzas_api.model.Usuario;
import com.Altahona.finanzas_api.repository.CategoriaRepository;
import com.Altahona.finanzas_api.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public List<CategoriaResponse> listarCategorias() {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        return categoriaRepository.findByUsuarioId(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoriaResponse crearCategoria(CategoriaRequest request) {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        Categoria categoria = Categoria.builder()
                .nombre(request.getNombre())
                .tipo(request.getTipo())
                .presupuestoMensual(request.getPresupuestoMensual())
                .color(request.getColor() != null ? request.getColor() : "#3B82F6")
                .usuario(usuario)
                .build();

        return toResponse(categoriaRepository.save(categoria));
    }

    public void eliminarCategoria(Long id) {
        Usuario usuario = authenticatedUserService.getCurrentUser();
        Categoria categoria = categoriaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada o no autorizada"));
        categoriaRepository.delete(categoria);
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return CategoriaResponse.builder()
                .id(categoria.getId())
                .nombre(categoria.getNombre())
                .tipo(categoria.getTipo())
                .presupuestoMensual(categoria.getPresupuestoMensual())
                .color(categoria.getColor())
                .build();
    }
}
