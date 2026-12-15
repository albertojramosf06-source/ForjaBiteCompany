
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import es.uclm.rental_platform.service.DeseoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Añadido nuevo para #64
@Controller
public class DeseoController
{

  private static final Logger LOG = LoggerFactory.getLogger(DeseoController.class);

  //Se repetia mucho
  private static final String LOGIN = "redirect:/iniciar-sesion";

  private final DeseoService deseoService;

  public DeseoController(DeseoService deseoService)
  {
    this.deseoService = deseoService;
  }

  @GetMapping("/deseos")
  public String mostrarDeseos(@SessionAttribute(required = false) Long usuarioId, Model model)
  {
    if (usuarioId == null)
    {
      return LOGIN;
    }
    model.addAttribute("deseos", deseoService.misDeseos(usuarioId));
    return "deseos";
  }

  @PostMapping("/propiedades/{id}/guardar-deseo")
  public String guardar(@PathVariable Long id, @SessionAttribute(required = false) Long usuarioId,
             RedirectAttributes redirectAttributes)
  {
    if (usuarioId == null)
    {
      return LOGIN;
    }
    try
    {
      deseoService.guardar(usuarioId, id);
      redirectAttributes.addFlashAttribute("exito", "Guardado en tu lista de deseos.");
    }
    catch (IllegalArgumentException exception)
    {
      LOG.debug("Solicitud rechazada por validacion", exception);
      redirectAttributes.addFlashAttribute("error", exception.getMessage());
    }
    return "redirect:/propiedades/" + id;
  }

  @PostMapping("/propiedades/{id}/quitar-deseo")
  public String quitar(@PathVariable Long id, @SessionAttribute(required = false) Long usuarioId,
            RedirectAttributes redirectAttributes)
  {
    if (usuarioId == null)
    {
      return LOGIN;
    }
    deseoService.quitar(usuarioId, id);
    redirectAttributes.addFlashAttribute("exito", "Quitado de tu lista de deseos.");
    return "redirect:/propiedades/" + id;
  }

  // Igual que en PropiedadController.
  @ExceptionHandler(SecurityException.class)
  public ResponseEntity<String> accesoDenegado(Throwable exception)
  {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
  }
}
