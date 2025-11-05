package com.example.Pasantias.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "pasantias")
public class Pasantia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    @NotBlank(message = "Los requisitos son obligatorios")
    @Column(length = 2000)
    private String requisitos;

    @Column(length = 1000)
    private String responsabilidades;

    @Column(length = 1000)
    private String beneficios;

    private String ubicacion;
    private String modalidad; // Presencial, Remoto, Híbrido
    private String duracion; // 3 meses, 6 meses, etc.
    private String area; // Tecnología, Marketing, Finanzas, etc.
    private Integer vacantes;

    @NotNull(message = "El campo es remunerado es obligatorio")
    private Boolean esRemunerado;

    private Double montoRemuneracion;

    @Enumerated(EnumType.STRING)
    private EstadoPasantia estado;

    @ManyToOne
    @JoinColumn(name = "empresa_id")
    private Usuario empresa;

    @OneToMany(mappedBy = "pasantia", cascade = CascadeType.ALL)
    private List<Aplicacion> aplicaciones = new ArrayList<>();

    private LocalDateTime fechaPublicacion;
    private LocalDateTime fechaExpiracion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public enum EstadoPasantia {
        BORRADOR, ABIERTA, CERRADA, PAUSADA
    }

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoPasantia.BORRADOR;
        }
        if (fechaPublicacion == null && estado == EstadoPasantia.ABIERTA) {
            fechaPublicacion = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
    // Asegúrate de tener getters y setters para 'area'
    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }
}