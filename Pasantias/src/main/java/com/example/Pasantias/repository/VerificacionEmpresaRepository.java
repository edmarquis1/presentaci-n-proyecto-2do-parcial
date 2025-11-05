package com.example.Pasantias.repository;

import com.example.Pasantias.model.VerificacionEmpresa;
import com.example.Pasantias.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
// En VerificacionEmpresaRepository.java
public interface VerificacionEmpresaRepository extends JpaRepository<VerificacionEmpresa, Long> {

    // Métodos existentes...
    Optional<VerificacionEmpresa> findByEmpresa(Usuario empresa);
    boolean existsByEmpresa(Usuario empresa);

    // ✅ NUEVOS MÉTODOS PARA ADMIN (AGREGAR ESTOS):
    List<VerificacionEmpresa> findAllByOrderByFechaSolicitudDesc();
    long countByEstado(VerificacionEmpresa.EstadoVerificacion estado);
    List<VerificacionEmpresa> findByEstado(VerificacionEmpresa.EstadoVerificacion estado);
}
