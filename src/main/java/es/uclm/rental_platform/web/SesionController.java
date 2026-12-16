// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import es.uclm.rental_platform.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

//Añadido nuevo para #12
@Controller
public class SesionController
{

  private static final Logger LOG = LoggerFactory.getLogger(SesionController.class);

  private static final String VISTA = "iniciar-sesion";

  private final UsuarioService usuarioService;

  public SesionController(UsuarioService usuarioService)
  {
    this.usuarioService = usuarioService;
  }

  @PostMapping("/cerrar-sesion")
  public String cerrarSesion(HttpSession session)
  {
    session.invalidate();
    return "redirect:/";
  }

  @GetMapping("/iniciar-sesion")
  public String mostrarInicioSesion()
  {
    return VISTA;
  }

  @PostMapping("/iniciar-sesion")
  public String iniciarSesion(@RequestParam(defaultValue = "") String email,
                @RequestParam(defaultValue = "") String contrasena,
                @RequestParam(defaultValue = "") String rol, //Añadido nuevo para #80
                HttpSession session, Model model, RedirectAttributes redirectAttributes)
  {
    try
    {
      var usuario = usuarioService.iniciarSesion(email, contrasena);

      //Añadido nuevo para #80: ha elegido un rol que no es el de su cuenta
      //Va despues de la contraseña, asi solo se lo digo a quien la sabe
      if (!rol.isEmpty() && !rol.equals(usuario.getRol()))
      {

        String suyo = usuario.getRol().toLowerCase(Locale.ROOT);
        return volverConError(model, "Esa cuenta es de " + suyo + ". Cambia la opción para entrar.", email, rol);

      }

      // La sesión guarda quién ha entrado y con qué rol.
      session.setAttribute("usuarioId", usuario.getId());
      session.setAttribute("nombre", usuario.getNombre());
      session.setAttribute("rol", usuario.getRol());
      redirectAttributes.addFlashAttribute("exito", "Has iniciado sesión como " + usuario.getNombre() + ".");
      return "redirect:/";
    }
    catch (IllegalArgumentException exception)
    {
      LOG.debug("Solicitud rechazada por validacion", exception);
      return volverConError(model, exception.getMessage(), email, rol);
    }
  }

  //Añadido nuevo para #80: vuelve a la pagina con el error y sin perder lo que habia puesto
  private static String volverConError(Model model, String error, String email, String rol)
  {

    model.addAttribute("error", error);
    model.addAttribute("email", email);
    model.addAttribute("rol", rol);

    return VISTA;

  }
}