
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// Añadido nuevo para #65
import es.uclm.rental_platform.service.FormularioException;
import es.uclm.rental_platform.service.UsuarioService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController
{

  private static final Logger LOG = LoggerFactory.getLogger(UsuarioController.class);
  private static final String VISTA_REGISTRO = "registro";
  private static final String ERROR = "error";


  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService)
  {
    this.usuarioService = usuarioService;
  }

  @ModelAttribute("paises")
  public Map<String, String> paises()
  {
    Map<String, String> paises = new TreeMap<>();
    var idioma = Locale.forLanguageTag("es");
    for (String codigo : Locale.getISOCountries())
    {
      paises.put(codigo, new Locale("", codigo).getDisplayCountry(idioma));
    }
    return paises;
  }

  //Añadido nuevo para #65: al abrir el formulario todavia no hay errores
  @ModelAttribute("errores")
  public Map<String, String> errores()
  {
    return Map.of();
  }

  @GetMapping("/usuarios/registro")
  public String mostrarRegistro()
  {
    return VISTA_REGISTRO;
  }

  @PostMapping("/usuarios/registro")
  public String registrarUsuario(@RequestParam(defaultValue = "") String email,
                 @RequestParam(defaultValue = "") String nombre,
                 @RequestParam(defaultValue = "") String apellidos,
                 @RequestParam(defaultValue = "") String tipoDocumento,
                 @RequestParam(defaultValue = "") String paisEmisor,
                 @RequestParam(defaultValue = "") String numeroDocumento,
                 // Añadido nuevo para #12
                 @RequestParam(defaultValue = "") String contrasena,
                 Model model, RedirectAttributes redirectAttributes)
  {
    try
    {
      usuarioService.registrarUsuario(email, nombre, apellidos, tipoDocumento, paisEmisor, numeroDocumento,
          // Añadido nuevo para #12
          contrasena);
      redirectAttributes.addFlashAttribute("exito", "Tu usuario se ha registrado correctamente.");
      return volverAlInicio(redirectAttributes);
    }
    catch (FormularioException exception)
    {
      mostrarErrores(model, exception);
    }
    catch (DataIntegrityViolationException exception)
    {
      mostrarErrorIntegridad(model, exception, "usuario");
    }
    conservarDatos(model, email, nombre, apellidos, tipoDocumento, paisEmisor, numeroDocumento);
    return VISTA_REGISTRO;
  }

  // Mismo formulario que el de usuarios, con los textos de propietario.
  @GetMapping("/propietarios/registro")
  public String mostrarRegistroPropietario(Model model)
  {
    model.addAttribute("esPropietario", true);
    return VISTA_REGISTRO;
  }

  @PostMapping("/propietarios/registro")
  public String registrarPropietario(@RequestParam(defaultValue = "") String email,
                   @RequestParam(defaultValue = "") String nombre,
                   @RequestParam(defaultValue = "") String apellidos,
                   @RequestParam(defaultValue = "") String tipoDocumento,
                   @RequestParam(defaultValue = "") String paisEmisor,
                   @RequestParam(defaultValue = "") String numeroDocumento,
                   // Añadido nuevo para #12
                   @RequestParam(defaultValue = "") String contrasena,
                   Model model, RedirectAttributes redirectAttributes)
  {
    try
    {
      usuarioService.registrarPropietario(email, nombre, apellidos, tipoDocumento, paisEmisor, numeroDocumento,
          // Añadido nuevo para #12
          contrasena);
      redirectAttributes.addFlashAttribute("exito", "Te has registrado como propietario correctamente.");
      redirectAttributes.addFlashAttribute("rol", "PROPIETARIO"); //Añadido nuevo para #80: sale ya elegido al entrar
      return volverAlInicio(redirectAttributes);
    }
    catch (FormularioException exception)
    {
      mostrarErrores(model, exception);
    }
    catch (DataIntegrityViolationException exception)
    {
      mostrarErrorIntegridad(model, exception, "propietario");
    }

    conservarDatos(model, email, nombre, apellidos, tipoDocumento, paisEmisor, numeroDocumento);
    model.addAttribute("esPropietario", true);
    return VISTA_REGISTRO;
  }

  private static void mostrarErrores(Model model, FormularioException exception)
  {
    LOG.debug("Solicitud rechazada por validacion", exception);
    model.addAttribute(ERROR, exception.getMessage());
    model.addAttribute("errores", exception.getErrores());
  }

  private static void mostrarErrorIntegridad(Model model, DataIntegrityViolationException exception, String rol)
  {
    // El mensaje de la base de datos puede incluir el correo o el documento.
    LOG.warn("Registro de {} rechazado por integridad de datos ({})",
        rol, exception.getMostSpecificCause().getClass().getSimpleName());
    model.addAttribute(ERROR, "No se ha podido guardar el " + rol
        + ". Revisa los datos y comprueba que el email o el documento no estén registrados.");
  }

  private static String volverAlInicio(RedirectAttributes redirectAttributes)
  {
    redirectAttributes.addFlashAttribute("registroCompletado", true);
    return "redirect:/";
  }

  private static void conservarDatos(Model model, String email, String nombre, String apellidos,
                String tipoDocumento, String paisEmisor, String numeroDocumento)
  {
    model.addAttribute("email", email);
    model.addAttribute("nombre", nombre);
    model.addAttribute("apellidos", apellidos);
    model.addAttribute("tipoDocumento", tipoDocumento);
    model.addAttribute("paisEmisor", paisEmisor);
    model.addAttribute("numeroDocumento", numeroDocumento);
  }
}
