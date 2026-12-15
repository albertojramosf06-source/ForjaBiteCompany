
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Añadido nuevo para #12
@Controller
public class SesionController {

  private static final Logger LOG = LoggerFactory.getLogger(SesionController.class);

  private final UsuarioService usuarioService;

  public SesionController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @PostMapping("/cerrar-sesion")
  public String cerrarSesion(HttpSession session) {
    session.invalidate();
    return "redirect:/";
  }

  @GetMapping("/iniciar-sesion")
  public String mostrarInicioSesion() {
    return "iniciar-sesion";
  }

  @PostMapping("/iniciar-sesion")
  public String iniciarSesion(@RequestParam(defaultValue = "") String email,
                @RequestParam(defaultValue = "") String contrasena,
                HttpSession session, Model model, RedirectAttributes redirectAttributes) {
    try {
      Usuario usuario = usuarioService.iniciarSesion(email, contrasena);
      // La sesión guarda quién ha entrado y con qué rol.
      session.setAttribute("usuarioId", usuario.getId());
      session.setAttribute("nombre", usuario.getNombre());
      session.setAttribute("rol", usuario.getRol());
      redirectAttributes.addFlashAttribute("exito", "Has iniciado sesión como " + usuario.getNombre() + ".");
      return "redirect:/";
    } catch (IllegalArgumentException exception) {
      LOG.debug("Solicitud rechazada por validacion", exception);
      model.addAttribute("error", exception.getMessage());
      model.addAttribute("email", email);
      return "iniciar-sesion";
    }
  }
}
