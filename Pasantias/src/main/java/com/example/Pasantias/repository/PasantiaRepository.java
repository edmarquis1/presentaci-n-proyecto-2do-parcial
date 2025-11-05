package com.example.Pasantias.repository;

import com.example.Pasantias.model.Pasantia;
import com.example.Pasantias.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PasantiaRepository extends JpaRepository<Pasantia, Long> {
    long count();

    List<Pasantia> findByEstado(Pasantia.EstadoPasantia estado);
    List<Pasantia> findByEmpresa(Usuario empresa);
    List<Pasantia> findByEmpresaAndEstado(Usuario empresa, Pasantia.EstadoPasantia estado);

    // VERSIÓN COMPLETA con 4 parámetros
    @Query("SELECT p FROM Pasantia p WHERE p.estado = 'ABIERTA' AND " +
            "(:titulo IS NULL OR LOWER(p.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))) AND " +
            "(:ubicacion IS NULL OR LOWER(p.ubicacion) LIKE LOWER(CONCAT('%', :ubicacion, '%'))) AND " +
            "(:modalidad IS NULL OR p.modalidad = :modalidad) AND " +
            "(:area IS NULL OR p.area = :area)")
    List<Pasantia> buscarPasantiasActivas(
            @Param("titulo") String titulo,
            @Param("ubicacion") String ubicacion,
            @Param("modalidad") String modalidad,
            @Param("area") String area);

    @Query("SELECT COUNT(p) FROM Pasantia p WHERE p.estado = 'ABIERTA'")
    long countPasantiasActivas();

    @Query("SELECT COUNT(p) FROM Pasantia p WHERE p.empresa = :empresa")
    long countByEmpresa(@Param("empresa") Usuario empresa);

    @Query("SELECT COUNT(p) FROM Pasantia p WHERE p.empresa = :empresa AND p.estado = 'ABIERTA'")
    long countByEmpresaAndAbierta(@Param("empresa") Usuario empresa);
}