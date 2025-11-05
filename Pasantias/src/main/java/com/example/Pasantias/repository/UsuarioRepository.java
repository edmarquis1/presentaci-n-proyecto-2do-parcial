package com.example.Pasantias.repository;

import com.example.Pasantias.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);

    // ✅ AGREGAR ESTE MÉTODO NUEVO:
    long countByTipoUsuario(Usuario.TipoUsuario tipoUsuario);

}