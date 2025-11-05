package com.example.Pasantias.controller;

import com.example.Pasantias.model.Usuario;
import com.example.Pasantias.model.VerificacionEmpresa;
import com.example.Pasantias.repository.UsuarioRepository;
import com.example.Pasantias.repository.VerificacionEmpresaRepository;
import com.example.Pasantias.repository.PasantiaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private VerificacionEmpresaRepository verificacionEmpresaRepository;

    @Autowired
    private PasantiaRepository pasantiaRepository;

    // 📊 DASHBOARD PRINCIPAL DEL ADMIN
    @GetMapping("/dashboard")
    public String dashboardAdmin(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        // Obtener usuario admin actual
        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Estadísticas para el dashboard
        long totalUsuarios = usuarioRepository.count();
        long totalEmpresas = usuarioRepository.countByTipoUsuario(Usuario.TipoUsuario.EMPRESA);
        long totalEstudiantes = usuarioRepository.countByTipoUsuario(Usuario.TipoUsuario.ESTUDIANTE);
        long totalPasantias = pasantiaRepository.count();

        // Solicitudes de verificación
        long solicitudesPendientes = verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.PENDIENTE);
        long solicitudesEnRevision = verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.EN_REVISION);

        model.addAttribute("usuario", admin);
        model.addAttribute("totalUsuarios", totalUsuarios);
        model.addAttribute("totalEmpresas", totalEmpresas);
        model.addAttribute("totalEstudiantes", totalEstudiantes);
        model.addAttribute("totalPasantias", totalPasantias);
        model.addAttribute("solicitudesPendientes", solicitudesPendientes);
        model.addAttribute("solicitudesEnRevision", solicitudesEnRevision);
        // ✅ AGREGAR ESTO PARA DEBUG:
        System.out.println("✅ AdminController ejecutado correctamente");
        System.out.println("✅ Usuario: " + admin.getNombreCompleto());
        System.out.println("✅ Total usuarios: " + totalUsuarios);
        System.out.println("✅ Redirigiendo a template: admin/dashboard-admin");

        return "admin/dashboard-admin";
    }

    // 📋 GESTIÓN DE SOLICITUDES DE VERIFICACIÓN
    @GetMapping("/solicitudes-verificacion")
    public String gestionSolicitudesVerificacion(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", admin); // ← ¡ESTA ES LA LÍNEA QUE FALTA!

        List<VerificacionEmpresa> solicitudes = verificacionEmpresaRepository.findAllByOrderByFechaSolicitudDesc();
        model.addAttribute("solicitudes", solicitudes);
        // ✅ AGREGAR DEBUG PARA VER LOS ESTADOS
        System.out.println("=== DEBUG SOLICITUDES DE VERIFICACIÓN ===");
        for (VerificacionEmpresa solicitud : solicitudes) {
            System.out.println("Empresa: " + solicitud.getRazonSocial() +
                    " - Estado: " + solicitud.getEstado() +
                    " - Estado como String: '" + solicitud.getEstado().name() + "'");
        }
        System.out.println("Total solicitudes: " + solicitudes.size());

        // Agregar contadores por estado
        model.addAttribute("totalSolicitudes", solicitudes.size());
        model.addAttribute("pendientesCount", verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.PENDIENTE));
        model.addAttribute("enRevisionCount", verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.EN_REVISION));
        model.addAttribute("verificadasCount", verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.VERIFICADA));
        model.addAttribute("rechazadasCount", verificacionEmpresaRepository.countByEstado(VerificacionEmpresa.EstadoVerificacion.RECHAZADA));

        return "admin/solicitudes-verificacion";
    }
    // ✅ APROBAR VERIFICACIÓN
    @PostMapping("/solicitud-verificacion/{id}/aprobar")
    public String aprobarVerificacion(@PathVariable Long id,
                                      @RequestParam(required = false) String comentarios,
                                      Principal principal) { // ← AGREGAR 'Principal principal' aquí
            // ✅ AGREGAR ESTAS LÍNEAS:
            Usuario admin = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Admin no encontrado"));

            VerificacionEmpresa verificacion = verificacionEmpresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        verificacion.setEstado(VerificacionEmpresa.EstadoVerificacion.VERIFICADA);
        verificacion.setComentariosVerificador(comentarios != null ? comentarios : "Verificación aprobada");
        verificacion.setFechaVerificacion(LocalDateTime.now());
        verificacion.setVerificador(admin); // ← AGREGAR ESTA LÍNEA

        verificacionEmpresaRepository.save(verificacion);
        return "redirect:/admin/solicitudes-verificacion?exito=Aprobada";
    }

    // 🔍 MARCAR COMO EN REVISIÓN
    @PostMapping("/solicitud-verificacion/{id}/en-revision")
    public String marcarEnRevision(@PathVariable Long id,
                                   @RequestParam(required = false) String comentarios,
                                   Principal principal) { // ← AGREGAR Principal principal
        // ✅ AGREGAR ESTAS LÍNEAS:
        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Admin no encontrado"));

        VerificacionEmpresa verificacion = verificacionEmpresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        verificacion.setEstado(VerificacionEmpresa.EstadoVerificacion.EN_REVISION);
        if (comentarios != null && !comentarios.trim().isEmpty()) {
            verificacion.setComentariosVerificador(comentarios);
        }
        verificacion.setVerificador(admin);
        verificacionEmpresaRepository.save(verificacion);
        return "redirect:/admin/solicitudes-verificacion?exito=EnRevision";
    }

    // ❌ RECHAZAR VERIFICACIÓN
    @PostMapping("/solicitud-verificacion/{id}/rechazar")
    public String rechazarVerificacion(@PathVariable Long id,
                                       @RequestParam String comentarios,
                                       Principal principal) { // ← AGREGAR Principal principal
        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Admin no encontrado"));

        if (comentarios == null || comentarios.trim().isEmpty()) {
            return "redirect:/admin/solicitud-verificacion/" + id + "?error=ComentariosRequeridos";
        }

        VerificacionEmpresa verificacion = verificacionEmpresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        verificacion.setEstado(VerificacionEmpresa.EstadoVerificacion.RECHAZADA);
        verificacion.setComentariosVerificador(comentarios);
        verificacion.setFechaVerificacion(LocalDateTime.now());
        verificacion.setVerificador(admin); // ← AGREGAR ESTA LÍNEA

        verificacionEmpresaRepository.save(verificacion);
        return "redirect:/admin/solicitudes-verificacion?exito=Rechazada";
    }

    // 👥 GESTIÓN DE USUARIOS (tu código existente)
    @GetMapping("/usuarios")
    public String gestionUsuarios(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        // ✅ AGREGAR ESTAS LÍNEAS PARA OBTENER EL USUARIO ADMIN:
        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", admin);

        List<Usuario> usuarios = usuarioRepository.findAll();
        model.addAttribute("usuarios", usuarios);
        return "admin/gestion-usuarios";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model,Principal principal) {

        // ✅ AGREGAR ESTO PARA OBTENER EL ADMIN:
        if (principal != null) {
            Usuario admin = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            model.addAttribute("usuario", admin);
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuarioEditar", usuario); // Cambié el nombre para evitar conflicto
        return "admin/editar-usuario";
    }
    // 🛡️ MODERACIÓN DE CONTENIDO
    @GetMapping("/moderacion")
    public String moderacionContenido(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", admin);

        // Estadísticas para moderación (puedes personalizar estos valores)
        model.addAttribute("reportesPendientes", 3);
        model.addAttribute("pasantiasPorRevisar", 12);
        model.addAttribute("comentariosReportados", 5);
        model.addAttribute("usuariosReportados", 2);

        return "admin/moderacion-contenido";
    }

    // 📊 REPORTES Y ANALYTICS
    @GetMapping("/reportes")
    public String reportesAnalytics(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", admin);

        // Aquí puedes agregar datos para reportes
        return "admin/reportes-analytics";
    }

    // ⚙️ CONFIGURACIÓN DEL SISTEMA
    @GetMapping("/configuracion")
    public String configuracionSistema(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario admin = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", admin);

        return "admin/configuracion-sistema";
    }


}