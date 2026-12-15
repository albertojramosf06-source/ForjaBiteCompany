package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.DeseoRepository;
import es.uclm.rental_platform.repository.PropiedadRepository;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Añadido nuevo para #64
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:deseos_web_test;DB_CLOSE_ON_EXIT=FALSE")
class DeseoControllerTests {

    private static final String CONTRASENA = "secreta123";

    @Autowired private WebApplicationContext context;
    @Autowired private UsuarioService usuarioService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PropiedadRepository propiedadRepository;
    @Autowired private DeseoRepository deseoRepository;
    private MockMvc mockMvc;

    private Usuario inquilino;
    private Usuario propietario;
    private Propiedad casa;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        deseoRepository.deleteAll();
        propiedadRepository.deleteAll();
        usuarioRepository.deleteAll();

        inquilino = usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);
        propietario = usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);
        casa = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
                "Junto al puente", new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
    }

    private MockHttpSession sesionDe(Usuario usuario) {
        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuarioId", usuario.getId());
        sesion.setAttribute("nombre", usuario.getNombre());
        sesion.setAttribute("rol", usuario.getRol());
        return sesion;
    }

    @Test
    void guardarVerEnLaListaYQuitar() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        mockMvc.perform(get("/deseos").session(sesion))
                .andExpect(content().string(containsString("Todavía no has guardado ningún alojamiento.")));
        mockMvc.perform(get("/propiedades/{id}", casa.getId()).session(sesion))
                .andExpect(content().string(containsString("Guardar en mi lista")));

        mockMvc.perform(post("/propiedades/{id}/guardar-deseo", casa.getId()).session(sesion))
                .andExpect(redirectedUrl("/propiedades/" + casa.getId()))
                .andExpect(flash().attribute("exito", "Guardado en tu lista de deseos."));
        mockMvc.perform(get("/deseos").session(sesion))
                .andExpect(content().string(containsString("Casa del río")));
        mockMvc.perform(get("/propiedades/{id}", casa.getId()).session(sesion))
                .andExpect(content().string(containsString("Quitar de mi lista")))
                .andExpect(content().string(not(containsString("Guardar en mi lista"))));

        mockMvc.perform(post("/propiedades/{id}/quitar-deseo", casa.getId()).session(sesion))
                .andExpect(redirectedUrl("/propiedades/" + casa.getId()));
        assertEquals(0, deseoRepository.count());
    }

    @Test
    void noSeGuardaDosVecesNiFallaAlQuitarDosVeces() throws Exception {
        MockHttpSession sesion = sesionDe(inquilino);

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/propiedades/{id}/guardar-deseo", casa.getId()).session(sesion))
                    .andExpect(status().is3xxRedirection());
        }
        assertEquals(1, deseoRepository.count());

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/propiedades/{id}/quitar-deseo", casa.getId()).session(sesion))
                    .andExpect(status().is3xxRedirection());
        }
        assertEquals(0, deseoRepository.count());
    }

    @Test
    void cadaInquilinoTieneSuLista() throws Exception {
        Usuario otro = usuarioService.registrarUsuario("luis@example.com", "Luis", "Gil", "DNI", "ES", "00000000T", CONTRASENA);
        mockMvc.perform(post("/propiedades/{id}/guardar-deseo", casa.getId()).session(sesionDe(inquilino)))
                .andExpect(redirectedUrl("/propiedades/" + casa.getId()));
        mockMvc.perform(get("/deseos").session(sesionDe(inquilino)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(casa.getTitulo())));

        mockMvc.perform(get("/deseos").session(sesionDe(otro)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Casa del río"))));
    }

    @Test
    void haceFaltaSerInquilino() throws Exception {
        mockMvc.perform(get("/deseos")).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(post("/propiedades/{id}/guardar-deseo", casa.getId())).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(post("/propiedades/{id}/quitar-deseo", casa.getId())).andExpect(redirectedUrl("/iniciar-sesion"));
        mockMvc.perform(get("/deseos").session(sesionDe(propietario))).andExpect(status().isForbidden());
        mockMvc.perform(post("/propiedades/{id}/guardar-deseo", casa.getId()).session(sesionDe(propietario)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/propiedades/{id}", casa.getId()))
                .andExpect(content().string(not(containsString("Guardar en mi lista"))));

        assertEquals(0, deseoRepository.count());
    }

    @Test
    void noSePuedeGuardarUnAlojamientoQueNoExiste() throws Exception {
        mockMvc.perform(post("/propiedades/99999/guardar-deseo").session(sesionDe(inquilino)))
                .andExpect(flash().attribute("error", "Ese alojamiento ya no existe."));
        assertEquals(0, deseoRepository.count());
    }

}
