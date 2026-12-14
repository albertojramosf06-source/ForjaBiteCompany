package es.uclm.rental_platform.web;

import es.uclm.rental_platform.service.PropiedadService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/propiedades/nueva")
public class PropiedadController {
    private final PropiedadService propiedades;

    public PropiedadController(PropiedadService propiedades) {
        this.propiedades = propiedades;
    }

    @GetMapping
    public String formulario(@SessionAttribute(required = false) Long usuarioId) {
        if (usuarioId == null) {
            return "redirect:/iniciar-sesion";
        }
        propiedades.exigirPropietario(usuarioId);
        return "propiedad";
    }

    @PostMapping
    public String publicar(@SessionAttribute(required = false) Long usuarioId,
                           @RequestParam(defaultValue = "") String titulo,
                           @RequestParam(defaultValue = "") String ubicacion,
                           @RequestParam(defaultValue = "") String descripcion,
                           @RequestParam(defaultValue = "") String precio,
                           @RequestParam(defaultValue = "") String tipo,
                           @RequestParam(defaultValue = "") String modalidad,
                           Model model, RedirectAttributes redirect) {
        if (usuarioId == null) {
            return "redirect:/iniciar-sesion";
        }
        try {
            propiedades.publicar(usuarioId, titulo, ubicacion, descripcion, precio, tipo, modalidad);
            redirect.addFlashAttribute("exito", "Tu alojamiento ya está publicado.");
            return "redirect:/";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "propiedad";
        }
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public String accesoDenegado(SecurityException ex) {
        return ex.getMessage();
    }
}
