package com.Altahona.finanzas_api.model;

import com.Altahona.finanzas_api.model.enums.TipoTransaccion;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTransaccion tipo; // INGRESO o EGRESO

    @Column(name = "presupuesto_mensual", precision = 15, scale = 2)
    private BigDecimal presupuestoMensual;

    @Column(length = 20)
    private String color; // Ej. "#FF5733" para gráficos en Angular

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "categoria")
    @Builder.Default
    private List<Transaccion> transacciones = new ArrayList<>();
}

