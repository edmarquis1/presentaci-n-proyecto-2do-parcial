package com.example.Pasantias.repository;

import com.example.Pasantias.model.Documento;
import com.example.Pasantias.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findByEstudiante(Usuario estudiante);
    List<Documento> findByEstudianteAndTipoDocumento(Usuario estudiante, String tipoDocumento);
    Optional<Documento> findByEstudianteAndEsPrincipalTrue(Usuario estudiante);
}