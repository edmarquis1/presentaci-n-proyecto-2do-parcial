package com.example.Pasantias.controller;

import com.example.Pasantias.model.Usuario;
import com.example.Pasantias.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
public class MainController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Email o contraseña incorrectos");
        }
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    // ✅ CORREGIDO: Redirección por rol
    @GetMapping("/redirect-by-role")
    public String redirectByRole(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().iterator().next().getAuthority();

        System.out.println("Redirigiendo usuario: " + principal.getName() + " - Rol: " + role);

        switch (role) {
            case "ADMINISTRADOR":
                return "redirect:/admin/dashboard";
            case "EMPRESA":
                return "redirect:/empresa/dashboard";
            case "ESTUDIANTE":
            default:
                return "redirect:/estudiante/dashboard";
        }
    }

    // ✅ ELIMINAR endpoints duplicados de dashboard y usar estos:

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute Usuario usuario,
                                   BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "registro";
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            model.addAttribute("error", "El email ya está registrado");
            return "registro";
        }

        // Encriptar contraseña antes de guardar
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Si no se selecciona tipo, asignar ESTUDIANTE por defecto
        if (usuario.getTipoUsuario() == null) {
            usuario.setTipoUsuario(Usuario.TipoUsuario.ESTUDIANTE);
        }

        usuarioRepository.save(usuario);

        model.addAttribute("exito", "Registro exitoso. Ahora puedes iniciar sesión.");
        return "login";
    }
}