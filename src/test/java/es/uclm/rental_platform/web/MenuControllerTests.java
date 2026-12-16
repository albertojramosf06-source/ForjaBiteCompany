package es.uclm.rental_platform.web;

import es.uclm.rental_platform.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Añadido nuevo para #80
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:menu_web_test;DB_CLOSE_ON_EXIT=FALSE")
class MenuControllerTests {

    private static final String ALOJAMIENTOS = ">Alojamientos</a>";
    private static final String INICIAR = ">Iniciar sesión</a>";
    private static final String RESERVAS = ">Mis reservas</a>";
    private static final String DESEOS = ">Lista de deseos</a>";
    private static final String SOLICITUDES = ">Solicitudes</a>";
    private static final String PUBLICAR = ">Publicar</a>";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioService usuarioService;

    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testSinSesionSoloSaleIniciarSesion() throws Exception {

        mockMvc.perform(get("/alojamientos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(INICIAR)))
                .andExpect(content().string(not(containsString(RESERVAS))))
                .andExpect(content().string(not(containsString(SOLICITUDES))));

    }

    @Test
    void testElInquilinoVeSusReservasYSuLista() throws Exception {

        mockMvc.perform(get("/").sessionAttr("usuarioId", 1L).sessionAttr("rol", "INQUILINO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(RESERVAS)))
                .andExpect(content().string(containsString(DESEOS)))
                .andExpect(content().string(not(containsString(SOLICITUDES))))
                .andExpect(content().string(not(containsString(INICIAR))));

    }

    @Test
    void testElPropietarioVeLasSolicitudesYPublicar() throws Exception {

        mockMvc.perform(get("/").sessionAttr("usuarioId", 1L).sessionAttr("rol", "PROPIETARIO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(SOLICITUDES)))
                .andExpect(content().string(containsString(PUBLICAR)))
                .andExpect(content().string(not(containsString(RESERVAS))));

    }

    //El formulario tiene que llevar a la parte de los resultados, que es la que tiene el id ofertas
    @Test
    void testAlBuscarSeBajaALosResultados() throws Exception {

        mockMvc.perform(get("/alojamientos").param("destino", "talavera"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/alojamientos#ofertas\"")))
                .andExpect(content().string(containsString("id=\"ofertas\"")));

    }

    //El menu esta en la cabecera de home.html y las demas paginas la usan, asi que tiene que salir en todas
    @Test
    void testElMenuSaleEnTodasLasPaginasALasQueLleva() throws Exception {

        Long inquilino = usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "12345678Z", "secreta123").getId();
        Long propietario = usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz",
                "DNI", "ES", "87654321X", "secreta123").getId();

        String[] delInquilino = {"/", "/alojamientos", "/reservas", "/deseos"};
        String[] delPropietario = {"/", "/alojamientos", "/reservas/solicitudes", "/propiedades/nueva"};

        for (String pagina : delInquilino) {
            comprobarMenu(pagina, inquilino, "INQUILINO", RESERVAS);
        }

        for (String pagina : delPropietario) {
            comprobarMenu(pagina, propietario, "PROPIETARIO", SOLICITUDES);
        }

    }

    private void comprobarMenu(String pagina, Long usuario, String rol, String enlace) throws Exception {

        mockMvc.perform(get(pagina).sessionAttr("usuarioId", usuario).sessionAttr("rol", rol))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ALOJAMIENTOS)))
                .andExpect(content().string(containsString(enlace)))
                .andExpect(content().string(containsString("/js/menu.js")));

    }

}