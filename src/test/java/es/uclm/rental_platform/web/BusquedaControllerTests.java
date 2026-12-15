package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Pago;
import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.ReservaRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Buscador de la portada (#4), sin iniciar sesión.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:busqueda_web_test;DB_CLOSE_ON_EXIT=FALSE")
class BusquedaControllerTests {
    @Autowired private WebApplicationContext contexto;
    @Autowired private PropiedadRepository propiedades;
    @Autowired private ReservaRepository reservas;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private UsuarioService servicio;
    private MockMvc web;
    private Propiedad casa;

    @BeforeEach
    void preparar() {
        web = MockMvcBuilders.webAppContextSetup(contexto).build();
        reservas.deleteAll();
        propiedades.deleteAll();
        usuarios.deleteAll();
        Usuario propietario = servicio.registrarPropietario("eva@example.com", "Eva", "Díaz",
                "DNI", "ES", "87654321X", "secreta123");
        casa = propiedades.save(new Propiedad(propietario, "Casa del río", "Toledo",
                "Junto al puente", new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
        propiedades.save(new Propiedad(propietario, "Habitación norte", "Talavera",
                "Con vistas", new BigDecimal("30.00"), "HABITACION", "CONFIRMACION"));
    }

    private static String dia(int dias) {
        return LocalDate.now().plusDays(dias).toString();
    }

    @Test
    void portadaMuestraElBuscadorYTodasLasOfertas() throws Exception {
        web.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("role=\"search\"")))
                .andExpect(content().string(containsString("Últimos alojamientos")))
                .andExpect(content().string(containsString("Casa del río")))
                .andExpect(content().string(containsString("Habitación norte")));
    }

    @Test
    void buscarMuestraSoloLasCoincidenciasYConservaLosCriterios() throws Exception {
        web.perform(get("/").param("destino", "toledo").param("tipo", "VIVIENDA")
                        .param("entrada", dia(5)).param("salida", dia(7)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Alojamientos encontrados")))
                .andExpect(content().string(containsString("1 alojamiento coincide con tu búsqueda.")))
                .andExpect(content().string(containsString("Casa del río")))
                .andExpect(content().string(not(containsString("Habitación norte"))))
                .andExpect(content().string(containsString("value=\"toledo\"")))
                .andExpect(content().string(containsString("value=\"" + dia(5) + "\"")))
                .andExpect(content().string(containsString("<option value=\"VIVIENDA\" selected=\"selected\">Viviendas</option>")));
    }

    @Test
    void sinAlojamientosLibresLaRespuestaSigueSiendoValida() throws Exception {
        Usuario inquilino = servicio.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "12345678Z", "secreta123");
        reservas.save(new Reserva(inquilino, casa, LocalDate.now().plusDays(5), LocalDate.now().plusDays(9),
                new BigDecimal("302.00"), "CONFIRMADA", new Pago("PAYPAL"))); // #63
        web.perform(get("/").param("destino", "Toledo").param("entrada", dia(6)).param("salida", dia(8)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No hay alojamientos disponibles con esos criterios.")))
                .andExpect(content().string(not(containsString("Ver detalle"))));
    }

    @Test
    void fechasIncorrectasMuestranElErrorYElCatalogo() throws Exception {
        web.perform(get("/").param("entrada", dia(7)).param("salida", dia(5)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La fecha de salida debe ser posterior a la de entrada.")))
                .andExpect(content().string(containsString("Últimos alojamientos")))
                .andExpect(content().string(containsString("Casa del río")));
    }
}
