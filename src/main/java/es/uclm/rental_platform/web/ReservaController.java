package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.service.ReservaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Añadido nuevo para #60
@Controller
public class ReservaController {

    //Añadido nuevo para #61, se repetian mucho
    private static final String LOGIN = "redirect:/iniciar-sesion";
    private static final String EXITO = "exito";
    private static final String ERROR = "error";

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping("/propiedades/{id}/reservar")
    public String reservar(@PathVariable Long id,
                           @SessionAttribute(required = false) Long usuarioId,
                           @RequestParam(defaultValue = "") String entrada,
                           @RequestParam(defaultValue = "") String salida,
                           @RequestParam(defaultValue = "") String metodoPago,
                           RedirectAttributes redirectAttributes) {

        if (usuarioId == null) {
            return "redirect:/iniciar-sesion";
        }
        try {
            Reserva reserva = reservaService.reservar(usuarioId, id, entrada, salida, metodoPago);
            if ("CONFIRMADA".equals(reserva.getEstado())) {
                redirectAttributes.addFlashAttribute("exito", "Tu reserva está confirmada.");
            } else {
                redirectAttributes.addFlashAttribute("exito", "Solicitud enviada. Falta que el propietario la confirme.");
            }
        } catch (IllegalArgumentException exception) {
            //Se guardan las fechas para que no tenga que ponerlas otra vez
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            redirectAttributes.addFlashAttribute("entrada", entrada);
            redirectAttributes.addFlashAttribute("salida", salida);
            redirectAttributes.addFlashAttribute("metodoPago", metodoPago);
        }
        return "redirect:/propiedades/" + id;

    }

    //Añadido nuevo para #61
    @GetMapping("/reservas/solicitudes")
    public String mostrarSolicitudes(@SessionAttribute(required = false) Long usuarioId, Model model) {
        if (usuarioId == null) {
            return LOGIN;
        }
        model.addAttribute("solicitudes", reservaService.solicitudesPendientes(usuarioId));
        return "solicitudes";
    }

    //Añadido nuevo para #61
    @PostMapping("/reservas/{id}/confirmar")
    public String confirmar(@PathVariable Long id, @SessionAttribute(required = false) Long usuarioId,
                            RedirectAttributes redirectAttributes) {
        if (usuarioId == null) {
            return LOGIN;
        }
        try {
            reservaService.confirmar(usuarioId, id);
            redirectAttributes.addFlashAttribute(EXITO, "Reserva confirmada.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(ERROR, exception.getMessage());
        }
        return "redirect:/reservas/solicitudes";
    }

    //Añadido nuevo para #61
    @PostMapping("/reservas/{id}/rechazar")
    public String rechazar(@PathVariable Long id, @SessionAttribute(required = false) Long usuarioId,
                           RedirectAttributes redirectAttributes) {
        if (usuarioId == null) {
            return LOGIN;
        }
        try {
            reservaService.rechazar(usuarioId, id);
            redirectAttributes.addFlashAttribute(EXITO, "Solicitud rechazada. Se ha devuelto el dinero y las fechas vuelven a estar libres.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(ERROR, exception.getMessage());
        }
        return "redirect:/reservas/solicitudes";
    }

        //Añadido nuevo para #62
    @GetMapping("/reservas")
    public String mostrarMisReservas(@SessionAttribute(required = false) Long usuarioId, Model model) {
        if (usuarioId == null) {
            return "redirect:/iniciar-sesion";
        }
        model.addAttribute("reservas", reservaService.misReservas(usuarioId));
        return "reservas";
    }

    // Igual que en PropiedadController.
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public String accesoDenegado(SecurityException exception) {
        return exception.getMessage();
    }
}