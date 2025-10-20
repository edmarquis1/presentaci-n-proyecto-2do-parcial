package com.example.billetera.service;

import com.example.billetera.model.Usuario;
import com.example.billetera.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<Usuario> findByUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    // ✅ CORREGIDO: Solo hashear la contraseña si es un usuario nuevo o la contraseña cambió
    public Usuario save(Usuario usuario) {
        // Verificar si es un usuario nuevo (sin ID) o si la contraseña fue modificada
        if (usuario.getId() == null) {
            // Usuario nuevo - hashear la contraseña
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        } else {
            // Usuario existente - mantener la contraseña actual si no se modificó
            Usuario usuarioExistente = usuarioRepository.findById(usuario.getId()).orElse(null);
            if (usuarioExistente != null && !usuario.getPassword().equals(usuarioExistente.getPassword())) {
                // Solo si la contraseña cambió, hashearla
                usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
        }
        return usuarioRepository.save(usuario);
    }

    // ✅ NUEVO MÉTODO: Para actualizar solo el saldo sin modificar la contraseña
    public void actualizarSaldo(Usuario usuario, BigDecimal nuevoSaldo) {
        usuario.setSaldo(nuevoSaldo);
        usuarioRepository.save(usuario);
    }

    // ✅ NUEVO MÉTODO: Para actualizar usuario sin modificar la contraseña
    public Usuario actualizarUsuario(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> findById(Long id) {
        return usuarioRepository.findById(id);
    }
}