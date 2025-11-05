package com.example.Pasantias.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "aplicaciones")
public class Aplicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    @ManyToOne
    @JoinColumn(name = "pasantia_id")
    private Pasantia pasantia;

    private String cvArchivo;
    private String cartaMotivacion;
    private String otrosDocumentos;

    @Enumerated(EnumType.STRING)
    private EstadoAplicacion estado;

    private LocalDateTime fechaAplicacion;
    private String comentariosEmpresa;

    public enum EstadoAplicacion {
        PENDIENTE, REVISION, ACEPTADA, RECHAZADA, ENTREVISTA
    }

    @PrePersist
    protected void onCreate() {
        fechaAplicacion = LocalDateTime.now();
        estado = EstadoAplicacion.PENDIENTE;
    }
    public boolean isCancelable() {
        return this.estado == EstadoAplicacion.PENDIENTE;
    }
}