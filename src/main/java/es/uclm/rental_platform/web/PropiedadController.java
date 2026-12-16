
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// Añadido nuevo para #64
import es.uclm.rental_platform.service.DeseoService;
import es.uclm.rental_platform.service.PropiedadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Añadido nuevo para #60
import java.time.LocalDate;

@Controller
@RequestMapping("/propiedades")
public class PropiedadController
{

  private static final Logger LOG = LoggerFactory.getLogger(PropiedadController.class);
  private final PropiedadService propiedades;
  // Añadido nuevo para #64
  private final DeseoService deseos;

  // Añadido nuevo para #64
  public PropiedadController(PropiedadService propiedades, DeseoService deseos)
  {
    this.propiedades = propiedades;
    this.deseos = deseos;
  }

  @GetMapping("/{id}")
  public ModelAndView detalle(@PathVariable Long id,
                // Añadido nuevo para #64
                @SessionAttribute(required = false) Long usuarioId)
  {
    var inmueble = propiedades.buscarPorId(id);
    var vista = new ModelAndView("detalle-propiedad");
    if (inmueble.isEmpty())
    {
      vista.setStatus(HttpStatus.NOT_FOUND);
    }
    else
    {
      vista.addObject("oferta", inmueble.get());
      // Añadido nuevo para #60, para no dejar elegir dias pasados
      vista.addObject("hoy", LocalDate.now().toString());
      // Añadido nuevo para #64
      vista.addObject("guardado", deseos.estaGuardado(usuarioId, id));
    }
    return vista;
  }

  @GetMapping("/nueva")
  public String formulario(@SessionAttribute(required = false) Long usuarioId)
  {
    if (usuarioId == null)
    {
      return "redirect:/iniciar-sesion";
    }
    propiedades.exigirPropietario(usuarioId);
    return "propiedad";
  }

  @PostMapping("/nueva")
  public String publicar(@SessionAttribute(required = false) Long usuarioId,
             @RequestParam(defaultValue = "") String titulo,
             @RequestParam(defaultValue = "") String ubicacion,
             @RequestParam(defaultValue = "") String descripcion,
             @RequestParam(defaultValue = "") String precio,
             @RequestParam(defaultValue = "") String tipo,
             @RequestParam(defaultValue = "") String modalidad,
             Model model, RedirectAttributes redirect)
  {
    if (usuarioId == null)
    {
      return "redirect:/iniciar-sesion";
    }
    try
    {
      propiedades.publicar(usuarioId, titulo, ubicacion, descripcion, precio, tipo, modalidad);
      redirect.addFlashAttribute("exito", "Tu alojamiento ya está publicado.");
      return "redirect:/";
    }
    catch (IllegalArgumentException ex)
    {
      LOG.debug("Solicitud rechazada por validacion", ex);
      model.addAttribute("error", ex.getMessage());
      return "propiedad";
    }
  }

  @ExceptionHandler(SecurityException.class)
  public ResponseEntity<String> accesoDenegado(Throwable exception)
  {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
  }
}
