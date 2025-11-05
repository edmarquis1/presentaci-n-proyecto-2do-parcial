package com.example.Pasantias.controller;

import com.example.Pasantias.model.*;
import com.example.Pasantias.repository.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/empresa")
public class EmpresaController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasantiaRepository pasantiaRepository;

    @Autowired
    private AplicacionRepository aplicacionRepository;

    @Autowired
    private VerificacionEmpresaRepository verificacionEmpresaRepository;

    @GetMapping("/dashboard")
    public String dashboardEmpresa(Model model, Principal principal) {
        try {
            if (principal == null) {
                return "redirect:/login";
            }

            Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

            // Verificación de empresa
            Optional<VerificacionEmpresa> verificacion = verificacionEmpresaRepository.findByEmpresa(empresa);



            // Estadísticas
            long totalPasantias = pasantiaRepository.countByEmpresa(empresa);
            long pasantiasAbiertas = pasantiaRepository.countByEmpresaAndAbierta(empresa);
            List<Pasantia> pasantiasRecientes = pasantiaRepository.findByEmpresa(empresa);

            // Total de aplicaciones recibidas
            long totalAplicaciones = 0;
            for (Pasantia pasantia : pasantiasRecientes) {
                totalAplicaciones += aplicacionRepository.findByPasantia(pasantia).size();
            }

            model.addAttribute("empresa", empresa);
            model.addAttribute("totalPasantias", totalPasantias);
            model.addAttribute("pasantiasAbiertas", pasantiasAbiertas);
            model.addAttribute("totalAplicaciones", totalAplicaciones);
            model.addAttribute("pasantiasRecientes", pasantiasRecientes);
            model.addAttribute("verificacion", verificacion.orElse(null));

            return "empresa/dashboard-empresa";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/login?error=true";
        }
    }

    // REGISTRO Y VERIFICACIÓN
    @GetMapping("/solicitar-verificacion")
    public String solicitarVerificacion(Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        // Verificar si ya tiene una solicitud
        Optional<VerificacionEmpresa> verificacionExistente = verificacionEmpresaRepository.findByEmpresa(empresa);
        if (verificacionExistente.isPresent()) {
            model.addAttribute("error", "Ya tienes una solicitud de verificación en proceso");
            return "redirect:/empresa/dashboard";
        }

        model.addAttribute("empresa", empresa);
        model.addAttribute("verificacion", new VerificacionEmpresa());
        return "empresa/solicitar-verificacion";
    }

    @PostMapping("/solicitar-verificacion")
    public String procesarSolicitudVerificacion(
            @ModelAttribute @Valid VerificacionEmpresa verificacion,
            BindingResult result, Model model, Principal principal) {

        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        if (result.hasErrors()) {
            model.addAttribute("empresa", empresa);
            return "empresa/solicitar-verificacion";
        }

        // Verificar si ya tiene una solicitud
        if (verificacionEmpresaRepository.existsByEmpresa(empresa)) {
            model.addAttribute("error", "Ya tienes una solicitud de verificación en proceso");
            return "redirect:/empresa/dashboard";
        }
        // ✅ AGREGAR ESTA LÍNEA JUSTO AQUÍ (antes de guardar):
        verificacion.setEstado(VerificacionEmpresa.EstadoVerificacion.PENDIENTE);

        verificacion.setEmpresa(empresa);
        verificacionEmpresaRepository.save(verificacion);

        model.addAttribute("exito", "Solicitud de verificación enviada correctamente. Será revisada por nuestro equipo.");
        return "redirect:/empresa/dashboard";
    }

    // PUBLICAR PASANTÍAS
    @GetMapping("/publicar-pasantia")
    public String publicarPasantia(Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        model.addAttribute("empresa", empresa);
        model.addAttribute("pasantia", new Pasantia());
        return "empresa/publicar-pasantia";
    }

    @PostMapping("/publicar-pasantia")
    public String procesarPublicacionPasantia(
            @ModelAttribute @Valid Pasantia pasantia,
            BindingResult result, Model model, Principal principal) {

        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        if (result.hasErrors()) {
            model.addAttribute("empresa", empresa);
            return "empresa/publicar-pasantia";
        }

        pasantia.setEmpresa(empresa);
        pasantiaRepository.save(pasantia);

        model.addAttribute("exito", "Pasantía publicada correctamente");
        return "redirect:/empresa/mis-pasantias";
    }

    @GetMapping("/mis-pasantias")
    public String misPasantias(Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        List<Pasantia> pasantias = pasantiaRepository.findByEmpresa(empresa);

        model.addAttribute("empresa", empresa);
        model.addAttribute("pasantias", pasantias);
        return "empresa/mis-pasantias";
    }

    @GetMapping("/editar-pasantia/{id}")
    public String editarPasantia(@PathVariable Long id, Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Pasantia pasantia = pasantiaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar que la pasantía pertenece a la empresa
        if (!pasantia.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para editar esta pasantía");
            return "redirect:/empresa/mis-pasantias";
        }

        model.addAttribute("empresa", empresa);
        model.addAttribute("pasantia", pasantia);
        return "empresa/editar-pasantia";
    }

    @PostMapping("/editar-pasantia/{id}")
    public String procesarEdicionPasantia(
            @PathVariable Long id,
            @ModelAttribute @Valid Pasantia pasantiaActualizada,
            BindingResult result, Model model, Principal principal) {

        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        if (result.hasErrors()) {
            model.addAttribute("empresa", empresa);
            return "empresa/editar-pasantia";
        }

        Pasantia pasantiaExistente = pasantiaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar propiedad
        if (!pasantiaExistente.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para editar esta pasantía");
            return "redirect:/empresa/mis-pasantias";
        }

        // Actualizar campos
        pasantiaExistente.setTitulo(pasantiaActualizada.getTitulo());
        pasantiaExistente.setDescripcion(pasantiaActualizada.getDescripcion());
        pasantiaExistente.setRequisitos(pasantiaActualizada.getRequisitos());
        pasantiaExistente.setResponsabilidades(pasantiaActualizada.getResponsabilidades());
        pasantiaExistente.setBeneficios(pasantiaActualizada.getBeneficios());
        pasantiaExistente.setUbicacion(pasantiaActualizada.getUbicacion());
        pasantiaExistente.setModalidad(pasantiaActualizada.getModalidad());
        pasantiaExistente.setDuracion(pasantiaActualizada.getDuracion());
        pasantiaExistente.setArea(pasantiaActualizada.getArea());
        pasantiaExistente.setVacantes(pasantiaActualizada.getVacantes());
        pasantiaExistente.setEsRemunerado(pasantiaActualizada.getEsRemunerado());
        pasantiaExistente.setMontoRemuneracion(pasantiaActualizada.getMontoRemuneracion());
        pasantiaExistente.setEstado(pasantiaActualizada.getEstado());

        pasantiaRepository.save(pasantiaExistente);

        model.addAttribute("exito", "Pasantía actualizada correctamente");
        return "redirect:/empresa/mis-pasantias";
    }

    // Agrega estos métodos después del método editarPasantia

    @PostMapping("/pasantia/{id}/pausar")
    public String pausarPasantia(@PathVariable Long id, Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Pasantia pasantia = pasantiaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar propiedad
        if (!pasantia.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para pausar esta pasantía");
            return "redirect:/empresa/mis-pasantias";
        }

        pasantia.setEstado(Pasantia.EstadoPasantia.PAUSADA);
        pasantiaRepository.save(pasantia);

        model.addAttribute("exito", "Pasantía pausada correctamente");
        return "redirect:/empresa/mis-pasantias";
    }

    @PostMapping("/pasantia/{id}/publicar")
    public String publicarPasantia(@PathVariable Long id, Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Pasantia pasantia = pasantiaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar propiedad
        if (!pasantia.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para publicar esta pasantía");
            return "redirect:/empresa/mis-pasantias";
        }

        pasantia.setEstado(Pasantia.EstadoPasantia.ABIERTA);
        pasantiaRepository.save(pasantia);

        model.addAttribute("exito", "Pasantía publicada correctamente");
        return "redirect:/empresa/mis-pasantias";
    }

    @PostMapping("/pasantia/{id}/cerrar")
    public String cerrarPasantia(@PathVariable Long id, Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Pasantia pasantia = pasantiaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar propiedad
        if (!pasantia.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para cerrar esta pasantía");
            return "redirect:/empresa/mis-pasantias";
        }

        pasantia.setEstado(Pasantia.EstadoPasantia.CERRADA);
        pasantiaRepository.save(pasantia);

        model.addAttribute("exito", "Pasantía cerrada correctamente");
        return "redirect:/empresa/mis-pasantias";
    }




    // GESTIONAR APLICACIONES - MÉTODO ACTUALIZADO
    @GetMapping("/aplicaciones/{pasantiaId}")
    public String verAplicacionesPasantia(@PathVariable Long pasantiaId, Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Pasantia pasantia = pasantiaRepository.findById(pasantiaId)
                .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

        // Verificar propiedad
        if (!pasantia.getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para ver estas aplicaciones");
            return "redirect:/empresa/mis-pasantias";
        }

        List<Aplicacion> aplicaciones = aplicacionRepository.findByPasantia(pasantia);

        // Calcular estadísticas para la vista
        long totalAplicaciones = aplicaciones.size();
        long aplicacionesPendientes = aplicaciones.stream()
                .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.PENDIENTE)
                .count();
        long aplicacionesRevision = aplicaciones.stream()
                .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.REVISION)
                .count();
        long aplicacionesEntrevista = aplicaciones.stream()
                .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.ENTREVISTA)
                .count();
        long aplicacionesAceptadas = aplicaciones.stream()
                .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.ACEPTADA)
                .count();
        long aplicacionesRechazadas = aplicaciones.stream()
                .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.RECHAZADA)
                .count();

        model.addAttribute("empresa", empresa);
        model.addAttribute("pasantia", pasantia);
        model.addAttribute("aplicaciones", aplicaciones);
        model.addAttribute("totalAplicaciones", totalAplicaciones);
        model.addAttribute("aplicacionesPendientes", aplicacionesPendientes);
        model.addAttribute("aplicacionesRevision", aplicacionesRevision);
        model.addAttribute("aplicacionesEntrevista", aplicacionesEntrevista);
        model.addAttribute("aplicacionesAceptadas", aplicacionesAceptadas);
        model.addAttribute("aplicacionesRechazadas", aplicacionesRechazadas);

        return "empresa/aplicaciones-pasantia";
    }

    @PostMapping("/aplicaciones/{aplicacionId}/cambiar-estado")
    public String cambiarEstadoAplicacion(
            @PathVariable Long aplicacionId,
            @RequestParam Aplicacion.EstadoAplicacion nuevoEstado,
            @RequestParam(required = false) String comentarios,
            Model model, Principal principal) {

        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Aplicacion aplicacion = aplicacionRepository.findById(aplicacionId)
                .orElseThrow(() -> new RuntimeException("Aplicación no encontrada"));

        // Verificar propiedad
        if (!aplicacion.getPasantia().getEmpresa().getId().equals(empresa.getId())) {
            model.addAttribute("error", "No tienes permisos para modificar esta aplicación");
            return "redirect:/empresa/mis-pasantias";
        }

        aplicacion.setEstado(nuevoEstado);
        if (comentarios != null && !comentarios.trim().isEmpty()) {
            aplicacion.setComentariosEmpresa(comentarios);
        }

        aplicacionRepository.save(aplicacion);

        model.addAttribute("exito", "Estado de la aplicación actualizado correctamente");
        return "redirect:/empresa/aplicaciones/" + aplicacion.getPasantia().getId();
    }

    // COMUNICACIÓN CON ESTUDIANTES
    @GetMapping("/mensajes")
    public String mensajes(Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        model.addAttribute("empresa", empresa);
        return "empresa/mensajes";
    }

    @GetMapping("/perfil")
    public String perfilEmpresa(Model model, Principal principal) {
        Usuario empresa = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        Optional<VerificacionEmpresa> verificacion = verificacionEmpresaRepository.findByEmpresa(empresa);

        model.addAttribute("empresa", empresa);
        model.addAttribute("verificacion", verificacion.orElse(null));
        return "empresa/perfil";
    }
}