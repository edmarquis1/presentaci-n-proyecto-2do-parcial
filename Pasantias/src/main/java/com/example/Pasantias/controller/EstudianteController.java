package com.example.Pasantias.controller;

import com.example.Pasantias.model.*;
import com.example.Pasantias.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/estudiante")
public class EstudianteController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasantiaRepository pasantiaRepository;

    @Autowired
    private AplicacionRepository aplicacionRepository;

    @Autowired
    private DocumentoRepository documentoRepository;

    @GetMapping("/dashboard")
    public String dashboardEstudiante(Model model, Principal principal) {
        try {
            if (principal == null) {
                return "redirect:/login";
            }

            Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            List<Aplicacion> aplicacionesRecientes = aplicacionRepository.findByEstudianteOrderByFechaAplicacionDesc(estudiante);

            // ✅ CORREGIDO: Usar streams con Enum
            long totalAplicaciones = aplicacionesRecientes.size();
            long aplicacionesPendientes = aplicacionesRecientes.stream()
                    .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.PENDIENTE)
                    .count();
            long aplicacionesAceptadas = aplicacionesRecientes.stream()
                    .filter(a -> a.getEstado() == Aplicacion.EstadoAplicacion.ACEPTADA)
                    .count();

            long pasantiasDisponibles = pasantiaRepository.countPasantiasActivas();

            model.addAttribute("usuario", estudiante);
            model.addAttribute("totalAplicaciones", totalAplicaciones);
            model.addAttribute("aplicacionesPendientes", aplicacionesPendientes);
            model.addAttribute("aplicacionesAceptadas", aplicacionesAceptadas);
            model.addAttribute("pasantiasDisponibles", pasantiasDisponibles);
            model.addAttribute("aplicacionesRecientes", aplicacionesRecientes);

            return "estudiante/dashboard-estudiante";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/login?error=true";
        }
    }

    @GetMapping("/buscar-pasantias")
    public String buscarPasantias(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String ubicacion,
            @RequestParam(required = false) String modalidad,
            @RequestParam(required = false) String area,
            Model model, Principal principal) {

        Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Pasantia> pasantias = pasantiaRepository.buscarPasantiasActivas(titulo, ubicacion, modalidad, area);

        model.addAttribute("usuario", estudiante);
        model.addAttribute("pasantias", pasantias);
        model.addAttribute("titulo", titulo);
        model.addAttribute("ubicacion", ubicacion);
        model.addAttribute("modalidad", modalidad);
        model.addAttribute("area", area);

        return "estudiante/buscar-pasantias";
    }

    @GetMapping("/aplicar/{pasantiaId}")
    public String aplicarPasantia(@PathVariable Long pasantiaId,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        try {
            Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            Pasantia pasantia = pasantiaRepository.findById(pasantiaId)
                    .orElseThrow(() -> new RuntimeException("Pasantía no encontrada"));

            // Verificar si ya aplicó
            if (aplicacionRepository.existsByEstudianteAndPasantia(estudiante, pasantia)) {
                redirectAttributes.addFlashAttribute("error", "Ya has aplicado a esta pasantía");
                return "redirect:/estudiante/buscar-pasantias";
            }

            // Crear aplicación
            Aplicacion aplicacion = new Aplicacion();
            aplicacion.setEstudiante(estudiante);
            aplicacion.setPasantia(pasantia);
            aplicacion.setEstado(Aplicacion.EstadoAplicacion.PENDIENTE); // ✅ CORREGIDO: Usar Enum

            // Buscar CV principal del estudiante
            Optional<Documento> cvPrincipal = documentoRepository.findByEstudianteAndEsPrincipalTrue(estudiante);
            cvPrincipal.ifPresent(documento -> aplicacion.setCvArchivo(documento.getRutaArchivo()));

            aplicacionRepository.save(aplicacion);

            redirectAttributes.addFlashAttribute("exito", "¡Aplicación enviada correctamente!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al aplicar: " + e.getMessage());
        }

        return "redirect:/estudiante/mis-aplicaciones";
    }

    @GetMapping("/mis-aplicaciones")
    public String misAplicaciones(Model model, Principal principal) {
        Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Aplicacion> aplicaciones = aplicacionRepository.findByEstudianteOrderByFechaAplicacionDesc(estudiante);

        model.addAttribute("usuario", estudiante);
        model.addAttribute("aplicaciones", aplicaciones);

        return "estudiante/mis-aplicaciones";
    }

    @GetMapping("/mis-documentos")
    public String misDocumentos(Model model, Principal principal) {
        Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Documento> documentos = documentoRepository.findByEstudiante(estudiante);

        model.addAttribute("usuario", estudiante);
        model.addAttribute("documentos", documentos);

        return "estudiante/mis-documentos";
    }

    @PostMapping("/subir-documento")
    public String subirDocumento(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam("tipoDocumento") String tipoDocumento,
            @RequestParam(value = "esPrincipal", defaultValue = "false") Boolean esPrincipal,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Validaciones del archivo
            if (archivo.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Por favor selecciona un archivo");
                return "redirect:/estudiante/mis-documentos";
            }

            if (archivo.getSize() > 10 * 1024 * 1024) { // 10MB límite
                redirectAttributes.addFlashAttribute("error", "El archivo es demasiado grande (máx. 10MB)");
                return "redirect:/estudiante/mis-documentos";
            }

            // Crear documento
            Documento documento = new Documento();
            documento.setEstudiante(estudiante);
            documento.setNombreArchivo(archivo.getOriginalFilename());
            documento.setTipoDocumento(tipoDocumento);
            documento.setTamaño(archivo.getSize());
            documento.setEsPrincipal(esPrincipal);
            documento.setRutaArchivo("/uploads/" + archivo.getOriginalFilename()); // Ruta temporal

            // Si se marca como principal, desmarcar otros del mismo tipo
            if (esPrincipal) {
                List<Documento> documentosMismoTipo = documentoRepository.findByEstudianteAndTipoDocumento(estudiante, tipoDocumento);
                for (Documento doc : documentosMismoTipo) {
                    doc.setEsPrincipal(false);
                    documentoRepository.save(doc);
                }
            }

            documentoRepository.save(documento);

            redirectAttributes.addFlashAttribute("exito", "Documento subido correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al subir el documento: " + e.getMessage());
        }

        return "redirect:/estudiante/mis-documentos";
    }

    @PostMapping("/cancelar-aplicacion/{aplicacionId}")
    public String cancelarAplicacion(@PathVariable Long aplicacionId,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        try {
            Usuario estudiante = usuarioRepository.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            Aplicacion aplicacion = aplicacionRepository.findById(aplicacionId)
                    .orElseThrow(() -> new RuntimeException("Aplicación no encontrada"));

            // Verificar que la aplicación pertenece al estudiante
            if (!aplicacion.getEstudiante().getId().equals(estudiante.getId())) {
                redirectAttributes.addFlashAttribute("error", "No tienes permiso para cancelar esta aplicación");
                return "redirect:/estudiante/mis-aplicaciones";
            }

            // ✅ CORREGIDO: Comparar con Enum
            if (aplicacion.getEstado() != Aplicacion.EstadoAplicacion.PENDIENTE) {
                redirectAttributes.addFlashAttribute("error", "Solo se pueden cancelar aplicaciones pendientes");
                return "redirect:/estudiante/mis-aplicaciones";
            }

            aplicacionRepository.delete(aplicacion);
            redirectAttributes.addFlashAttribute("exito", "Aplicación cancelada correctamente");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar la aplicación: " + e.getMessage());
        }

        return "redirect:/estudiante/mis-aplicaciones";
    }
}