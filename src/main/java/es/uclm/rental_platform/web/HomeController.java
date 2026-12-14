package es.uclm.rental_platform.web;

import es.uclm.rental_platform.service.PropiedadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final PropiedadService propiedades;

    public HomeController(PropiedadService propiedades) {
        this.propiedades = propiedades;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("ofertas", propiedades.listar());
        return "home";
    }
}
