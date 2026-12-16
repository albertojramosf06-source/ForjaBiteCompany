// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import es.uclm.rental_platform.service.PropiedadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.time.LocalDate;

@Controller
public class HomeController
{

  private static final Logger LOG = LoggerFactory.getLogger(HomeController.class);
  private final PropiedadService propiedades;

  public HomeController(PropiedadService propiedades)
  {
    this.propiedades = propiedades;
  }

  //Añadido nuevo para #80: si no has entrado sale iniciar sesion, y si has entrado salen las viviendas
  @GetMapping("/")
  public String entrada(@SessionAttribute(required = false) Long usuarioId, Model model)
  {

    if (usuarioId == null)
    {
      return "iniciar-sesion";
    }

    return home("", "", "", "", model); //sin filtros, salen todas

  }

  //Cambiado para #80: antes era "/", ahora las viviendas tienen su direccion y se ven sin cuenta
  @GetMapping("/alojamientos")
  public String home(@RequestParam(defaultValue = "") String destino,
           @RequestParam(defaultValue = "") String tipo,
           @RequestParam(defaultValue = "") String entrada,
           @RequestParam(defaultValue = "") String salida,
           Model model)
  {
    // Búsqueda de #4: se conservan los criterios para mostrarlos en el formulario.
    boolean busqueda = !(destino.isBlank() && tipo.isEmpty() && entrada.isBlank() && salida.isBlank());
    model.addAttribute("destino", destino);
    model.addAttribute("tipo", tipo);
    model.addAttribute("entrada", entrada);
    model.addAttribute("salida", salida);
    model.addAttribute("hoy", LocalDate.now());
    model.addAttribute("busqueda", busqueda);
    try
    {
      model.addAttribute("ofertas", propiedades.buscar(destino, tipo, entrada, salida));
    }
    catch (IllegalArgumentException ex)
    {
      LOG.debug("Solicitud rechazada por validacion", ex);
      model.addAttribute("errorBusqueda", ex.getMessage());
      model.addAttribute("busqueda", false);
      model.addAttribute("ofertas", propiedades.listar());
    }
    return "home";
  }
}