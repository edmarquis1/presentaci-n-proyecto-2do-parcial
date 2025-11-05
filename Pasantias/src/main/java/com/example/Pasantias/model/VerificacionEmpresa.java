package com.example.Pasantias.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "verificacion_empresas")
public class VerificacionEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "empresa_id")
    private Usuario empresa;
    private String ruc;
    private String razonSocial;
    private String direccionFiscal;
    private String telefonoContacto;
    private String representanteLegal;
    private String documentoVerificacion; // Ruta al archivo subido
    // ✅ AGREGAR ESTE CAMPO NUEVO (Lombok generará automáticamente getVerificador() y setVerificador()):
    @ManyToOne
    @JoinColumn(name = "verificador_id")
    private Usuario verificador;

    @Enumerated(EnumType.STRING)
    private EstadoVerificacion estado;

    private String comentariosVerificador;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaVerificacion;

    public enum EstadoVerificacion {
        PENDIENTE, EN_REVISION, VERIFICADA, RECHAZADA
    }

    @PrePersist
    protected void onCreate() {
        fechaSolicitud = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoVerificacion.PENDIENTE;
        }
    }

}