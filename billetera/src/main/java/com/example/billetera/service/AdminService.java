package com.example.billetera.service;

import com.example.billetera.model.Usuario;
import com.example.billetera.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    public List<Usuario> obtenerTodosUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional
    public boolean recargarSaldoUsuario(Long usuarioId, BigDecimal monto) {
        Optional<Usuario> usuarioOpt = usuarioService.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.recargarSaldo(monto);
            usuarioService.actualizarUsuario(usuario);
            return true;
        }
        return false;
    }

    public Optional<Usuario> buscarUsuarioPorId(Long id) {
        return usuarioService.findById(id);
    }

    public List<Usuario> buscarUsuariosPorNombre(String nombre) {
        return usuarioRepository.findByNombreCompletoContainingIgnoreCase(nombre);
    }
}