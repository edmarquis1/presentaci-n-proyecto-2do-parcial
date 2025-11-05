package com.example.Pasantias.repository;

import com.example.Pasantias.model.Aplicacion;
import com.example.Pasantias.model.Usuario;
import com.example.Pasantias.model.Pasantia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AplicacionRepository extends JpaRepository<Aplicacion, Long> {

    List<Aplicacion> findByEstudiante(Usuario estudiante);
    List<Aplicacion> findByPasantia(Pasantia pasantia);
    Optional<Aplicacion> findByEstudianteAndPasantia(Usuario estudiante, Pasantia pasantia);
    boolean existsByEstudianteAndPasantia(Usuario estudiante, Pasantia pasantia);
    long countByEstudiante(Usuario estudiante);
    // Nuevos métodos para estadísticas
    @Query("SELECT COUNT(a) FROM Aplicacion a WHERE a.estudiante = :estudiante AND a.estado = :estado")
    long countByEstudianteAndEstado(@Param("estudiante") Usuario estudiante,
                                    @Param("estado") Aplicacion.EstadoAplicacion estado);

    List<Aplicacion> findByEstudianteOrderByFechaAplicacionDesc(Usuario estudiante);
    // ✅ NUEVO: Método para obtener aplicaciones recientes (limitado)
    @Query("SELECT a FROM Aplicacion a WHERE a.estudiante = :estudiante ORDER BY a.fechaAplicacion DESC LIMIT 5")
    List<Aplicacion> findTop5ByEstudianteOrderByFechaAplicacionDesc(@Param("estudiante") Usuario estudiante);
}