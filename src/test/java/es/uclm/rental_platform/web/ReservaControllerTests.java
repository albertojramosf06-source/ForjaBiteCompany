package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.Pago; //Añadido nuevo para #61
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.ReservaRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue; //Añadido nuevo para #61
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Añadido nuevo para #60
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservas_web_test;DB_CLOSE_ON_EXIT=FALSE")
class ReservaControllerTests {

    private static final String CONTRASENA = "secreta123";

    @Autowired private WebApplicationContext context;
    @Autowired private UsuarioService usuarioService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PropiedadRepository propiedadRepository;
    @Autowired private ReservaRepository reservaRepository;
    private MockMvc mockMvc;

    private Usuario inquilino;
    private Usuario propietario;
    private Propiedad inmediata;
    private Propiedad conSolicitud;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        //Primero las reservas, que si no la base de datos no deja borrar lo demas
        reservaRepository.deleteAll();
        propiedadRepository.deleteAll();
        usuarioRepository.deleteAll();

        inquilino = usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);
        propietario = usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);
        inmediata = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
                "Junto al puente", new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
        conSolicitud = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Habitación norte", "Talavera",
                "Con vistas", new BigDecimal("30.00"), "HABITACION", "CONFIRMACION"));
    }

    private MockHttpSession sesionDe(Usuario usuario) {
        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuarioId", usuario.getId());
        sesion.setAttribute("nombre", usuario.getNombre());
        sesion.setAttribute("rol", usuario.getRol());
        return sesion;
    }

    private String dentroDe(int dias) {
        return LocalDate.now().plusDays(dias).toString();
    }

    @Test
    void elFormularioSoloSaleSiEresInquilino() throws Exception {
        String formulario = "action=\"/propiedades/" + inmediata.getId() + "/reservar\"";

        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesionDe(inquilino)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(formulario)))
                .andExpect(content().string(containsString("data-precio=\"75.50\"")))
                .andExpect(content().string(containsString("min=\"" + dentroDe(0) + "\"")));
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesionDe(propietario)))
                .andExpect(content().string(not(containsString(formulario))));
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()))
                .andExpect(content().string(not(containsString(formulario))))
                .andExpect(content().string(containsString("Inicia sesión")));
    }

    @Test
    void reservarInmediataYVerElMensaje() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        mockMvc.perform(post("/propiedades/{id}/reservar", inmediata.getId()).session(sesion)
                        .param("entrada", dentroDe(10)).param("salida", dentroDe(12)).param("metodoPago", "PAYPAL"))
                .andExpect(redirectedUrl("/propiedades/" + inmediata.getId()))
                .andExpect(flash().attribute("exito", "Tu reserva está confirmada."));
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesion))
                .andExpect(content().string(containsString("Tu reserva está confirmada.")));

        assertEquals(1, reservaRepository.count());
        assertEquals("CONFIRMADA", reservaRepository.findAll().get(0).getEstado());
    }

    @Test
    void enviarSolicitudSiHaceFaltaConfirmacion() throws Exception {
        mockMvc.perform(post("/propiedades/{id}/reservar", conSolicitud.getId()).session(sesionDe(inquilino))
                        .param("entrada", dentroDe(10)).param("salida", dentroDe(12)).param("metodoPago", "PAYPAL"))
                .andExpect(flash().attribute("exito", "Solicitud enviada. Falta que el propietario la confirme."));

        assertEquals("PENDIENTE", reservaRepository.findAll().get(0).getEstado());
    }

    @Test
    void siHayErrorSeVeYNoSePierdenLasFechas() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        mockMvc.perform(post("/propiedades/{id}/reservar", inmediata.getId()).session(sesion)
                        .param("entrada", dentroDe(12)).param("salida", dentroDe(10)).param("metodoPago", "PAYPAL"))
                .andExpect(redirectedUrl("/propiedades/" + inmediata.getId()));
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesion))
                .andExpect(content().string(containsString("La fecha de salida debe ser posterior a la de entrada.")))
                .andExpect(content().string(containsString("value=\"" + dentroDe(12) + "\"")))
                .andExpect(content().string(containsString("value=\"" + dentroDe(10) + "\"")));

        assertEquals(0, reservaRepository.count());
    }

    @Test
    void sinSesionOSiendoPropietarioNoSePuedeReservar() throws Exception {
        mockMvc.perform(post("/propiedades/{id}/reservar", inmediata.getId())
                        .param("entrada", dentroDe(10)).param("salida", dentroDe(12)).param("metodoPago", "PAYPAL"))
                .andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(post("/propiedades/{id}/reservar", inmediata.getId()).session(sesionDe(propietario))
                        .param("entrada", dentroDe(10)).param("salida", dentroDe(12)).param("metodoPago", "PAYPAL"))
                .andExpect(status().isForbidden());

        assertEquals(0, reservaRepository.count());
    }

    //Añadido nuevo para #61
    private Long crearSolicitud() {
        Reserva reserva = reservaRepository.saveAndFlush(new Reserva(inquilino, conSolicitud,
                LocalDate.of(2030, 5, 10), LocalDate.of(2030, 5, 12), new BigDecimal("60.00"), "PENDIENTE", new Pago("TARJETA_DEBITO")));
        return reserva.getId();
    }

    @Test
    void elPropietarioVeLaSolicitudYLaConfirma() throws Exception {
        MockHttpSession sesion = sesionDe(propietario);
        Long id = crearSolicitud();

        mockMvc.perform(get("/").session(sesion))
                .andExpect(content().string(containsString("href=\"/reservas/solicitudes\"")));
        mockMvc.perform(get("/reservas/solicitudes").session(sesion))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Habitación norte")))
                .andExpect(content().string(containsString("Ana García")))
                .andExpect(content().string(containsString("10/05/2030")))
                .andExpect(content().string(containsString("12/05/2030")))
                .andExpect(content().string(containsString("60,00 €")));
        mockMvc.perform(post("/reservas/{id}/confirmar", id).session(sesion))
                .andExpect(redirectedUrl("/reservas/solicitudes"));
        mockMvc.perform(get("/reservas/solicitudes").session(sesion))
                .andExpect(content().string(containsString("Reserva confirmada.")))
                .andExpect(content().string(containsString("No tienes solicitudes pendientes.")));

        assertEquals("CONFIRMADA", reservaRepository.findById(id).orElseThrow().getEstado());
    }

    @Test
    void rechazarSolicitudYAvisarSiYaEstabaContestada() throws Exception {
        MockHttpSession sesion = sesionDe(propietario);
        Long id = crearSolicitud();

        mockMvc.perform(post("/reservas/{id}/rechazar", id).session(sesion))
                .andExpect(flash().attribute("exito", "Solicitud rechazada. Se ha devuelto el dinero y las fechas vuelven a estar libres."));
        assertEquals("RECHAZADA", reservaRepository.findById(id).orElseThrow().getEstado());

        mockMvc.perform(post("/reservas/{id}/rechazar", id).session(sesion))
                .andExpect(flash().attribute("error", "Esa solicitud ya estaba contestada."));
        mockMvc.perform(post("/reservas/{id}/confirmar", id).session(sesion))
                .andExpect(flash().attribute("error", "Esa solicitud ya estaba contestada."));
        assertEquals("RECHAZADA", reservaRepository.findById(id).orElseThrow().getEstado());
    }

    @Test
    void lasSolicitudesSonSoloParaElPropietario() throws Exception {
        Long id = crearSolicitud();

        mockMvc.perform(get("/reservas/solicitudes")).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(post("/reservas/{id}/confirmar", id)).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(post("/reservas/{id}/rechazar", id)).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(get("/reservas/solicitudes").session(sesionDe(inquilino))).andExpect(status().isForbidden());
        mockMvc.perform(post("/reservas/{id}/confirmar", id).session(sesionDe(inquilino))).andExpect(status().isForbidden());
        mockMvc.perform(get("/").session(sesionDe(inquilino)))
                .andExpect(content().string(not(containsString("/reservas/solicitudes"))));

        assertEquals("PENDIENTE", reservaRepository.findById(id).orElseThrow().getEstado());
    }

    //Se piden por la web y no con new Reserva para que siga valiendo cuando la reserva lleve el pago (#63)
    private void pedir(int entrada, int salida) throws Exception {
        mockMvc.perform(post("/propiedades/{id}/reservar", conSolicitud.getId()).session(sesionDe(inquilino))
                        .param("entrada", dentroDe(entrada)).param("salida", dentroDe(salida)).param("metodoPago", "PAYPAL"))
                .andExpect(flash().attribute("exito", "Solicitud enviada. Falta que el propietario la confirme."));
    }

    @Test
    void lasSolicitudesSalenEnTablaYLaQueEntraAntesPrimero() throws Exception {
        MockHttpSession sesion = sesionDe(propietario);
        pedir(20, 25);
        pedir(4, 6);

        String html = mockMvc.perform(get("/reservas/solicitudes").session(sesion))
                .andExpect(content().string(containsString("<td class=\"numero\">2</td>"))) //las noches
                .andExpect(content().string(containsString("<td class=\"numero\">5</td>")))
                .andExpect(content().string(containsString("<span>4</span>"))) //los dias que faltan
                .andExpect(content().string(containsString("<span>20</span>")))
                .andExpect(content().string(not(containsString("Contesta pronto")))) //faltan 4 dias, todavia no corre prisa
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.indexOf("<span>4</span>") < html.indexOf("<span>20</span>"));

        pedir(3, 4);
        mockMvc.perform(get("/reservas/solicitudes").session(sesion))
                .andExpect(content().string(containsString("Contesta pronto")));
    }

        //Añadido nuevo para #62
    @Test
    void misReservasMuestraCadaEstadoConSuTexto() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        mockMvc.perform(post("/propiedades/{id}/reservar", conSolicitud.getId())
                        .session(sesion)
                        .param("entrada", dentroDe(10))
                        .param("salida", dentroDe(12)).param("metodoPago", "PAYPAL"))
                .andExpect(redirectedUrl("/propiedades/" + conSolicitud.getId()));

        mockMvc.perform(get("/").session(sesion))
                .andExpect(content().string(containsString("href=\"/reservas\"")));

        mockMvc.perform(get("/reservas").session(sesion))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Habitación norte")))
                .andExpect(content().string(containsString("60,00 €")))
                .andExpect(content().string(containsString("Pendiente de confirmar")));

        var reserva = reservaRepository.findAll().get(0);
        reserva.setEstado("CONFIRMADA");
        reservaRepository.saveAndFlush(reserva);

        mockMvc.perform(get("/reservas").session(sesion))
                .andExpect(content().string(containsString(">Confirmada<")));

        reserva.setEstado("RECHAZADA");
        reservaRepository.saveAndFlush(reserva);

        mockMvc.perform(get("/reservas").session(sesion))
                .andExpect(content().string(containsString(">Rechazada<")));
    }

    @Test
    void misReservasVaciasYSinPermiso() throws Exception {
        mockMvc.perform(get("/reservas").session(sesionDe(inquilino)))
                .andExpect(content().string(containsString("Todavía no tienes reservas.")));

        mockMvc.perform(get("/reservas"))
                .andExpect(redirectedUrl("/iniciar-sesion"));

        mockMvc.perform(get("/reservas").session(sesionDe(propietario)))
                .andExpect(status().isForbidden());
    }

    @Test
    void elPagoSeVeEnMisReservasYSeDevuelveAlRechazar() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);
        Long id = crearSolicitud();

        mockMvc.perform(get("/reservas").session(sesion))
                .andExpect(content().string(containsString("Tarjeta de débito")))
                .andExpect(content().string(containsString(">Pagado<")));

        mockMvc.perform(post("/reservas/{id}/rechazar", id).session(sesionDe(propietario)));
        mockMvc.perform(get("/reservas").session(sesion))
                .andExpect(content().string(containsString(">Rechazada<")))
                .andExpect(content().string(containsString(">Dinero devuelto<")));
    }

    @Test
    void mostrarLosTresMetodosDePagoSimulado() throws Exception {
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesionDe(inquilino)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"metodoPago\"")))
                .andExpect(content().string(containsString("value=\"TARJETA_CREDITO\"")))
                .andExpect(content().string(containsString("value=\"TARJETA_DEBITO\"")))
                .andExpect(content().string(containsString("value=\"PAYPAL\"")))
                .andExpect(content().string(containsString("El pago es simulado")));
    }

    @Test
    void sinFormaDePagoNoSeReservaYSeConservanLasFechas() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        mockMvc.perform(post("/propiedades/{id}/reservar", inmediata.getId()).session(sesion)
                        .param("entrada", dentroDe(10)).param("salida", dentroDe(12)))
                .andExpect(flash().attribute("error", "Elige cómo quieres pagar."));
        mockMvc.perform(get("/propiedades/{id}", inmediata.getId()).session(sesion))
                .andExpect(content().string(containsString("Elige cómo quieres pagar.")))
                .andExpect(content().string(containsString("value=\"" + dentroDe(10) + "\"")));

        assertEquals(0, reservaRepository.count());
    }

}
