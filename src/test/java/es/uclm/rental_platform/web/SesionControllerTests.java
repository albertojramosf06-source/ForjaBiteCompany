package es.uclm.rental_platform.web;

import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Añadido nuevo para #12
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:sesion_web_test;DB_CLOSE_ON_EXIT=FALSE")
class SesionControllerTests
{

  private static final String CONTRASENA = "secreta123";

  @Autowired private WebApplicationContext context;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private UsuarioService usuarioService;
  private MockMvc mockMvc;

  @BeforeEach
  void preparar()
  {
    usuarioRepository.deleteAll();
    mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
  }

  @Test
  void testMostrarFormularioDeInicioSesion() throws Exception
  {
    mockMvc.perform(get("/iniciar-sesion"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("action=\"/iniciar-sesion\"")))
        .andExpect(content().string(containsString("name=\"contrasena\"")));
  }

  @Test
  void testInicioEnlazaAlInicioDeSesion() throws Exception
  {
    mockMvc.perform(get("/alojamientos"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/iniciar-sesion\"")));
  }

  @Test
  void testIniciarSesionCorrectaGuardaUsuarioYRolEnLaSesion() throws Exception
  {
    usuarioService.registrarPropietario("pedro@example.com", "Pedro", "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA);

    var resultado = mockMvc.perform(post("/iniciar-sesion")
            .param("email", "pedro@example.com").param("contrasena", CONTRASENA))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/"))
        .andExpect(flash().attribute("exito", "Has iniciado sesión como Pedro."))
        .andExpect(request().sessionAttribute("rol", "PROPIETARIO"))
        .andReturn();
    mockMvc.perform(get("/").sessionAttr("usuarioId", 1L).flashAttrs(resultado.getFlashMap()))
        .andExpect(content().string(containsString("Has iniciado sesión como Pedro.")));
  }

  @Test
  void testRechazarContrasenaIncorrectaYConservarEmail() throws Exception
  {
    usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

    mockMvc.perform(post("/iniciar-sesion").param("email", "ana@example.com").param("contrasena", "otraContrasena"))
        .andExpect(status().isOk())
        .andExpect(model().attribute("error", "El email o la contraseña no son correctos."))
        .andExpect(request().sessionAttributeDoesNotExist("usuarioId"))
        .andExpect(content().string(containsString("value=\"ana@example.com\"")));
  }

  @Test
  void testRechazarUsuarioNoRegistrado() throws Exception
  {
    mockMvc.perform(post("/iniciar-sesion").param("email", "nadie@example.com").param("contrasena", CONTRASENA))
        .andExpect(status().isOk())
        .andExpect(model().attribute("error", "El email o la contraseña no son correctos."))
        .andExpect(request().sessionAttributeDoesNotExist("usuarioId"));
  }

  //Añadido nuevo para #80: desde aqui, lo de elegir inquilino o propietario al entrar
  private MockHttpServletRequestBuilder entrarComo(String rol, String contrasena)
  {

    return post("/iniciar-sesion").param("email", "eva@example.com")
        .param("contrasena", contrasena).param("rol", rol);

  }

  @Test
  void testSinSesionLoPrimeroEsIniciarSesion() throws Exception
  {

    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("action=\"/iniciar-sesion\"")))
        .andExpect(content().string(containsString("value=\"INQUILINO\" checked=\"checked\"")))
        .andExpect(content().string(containsString("href=\"/alojamientos\"")));

  }

  @ParameterizedTest
  @CsvSource({"PROPIETARIO,INQUILINO,propietario", "INQUILINO,PROPIETARIO,inquilino"})
  void testNoDejaEntrarConElRolQueNoEs(String suyo, String elegido, String texto) throws Exception
  {

    if (suyo.equals("PROPIETARIO"))
    {
      usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);
    }
    else
    {
      usuarioService.registrarUsuario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);
    }

    mockMvc.perform(entrarComo(elegido, CONTRASENA))
        .andExpect(status().isOk())
        .andExpect(model().attribute("error", "Esa cuenta es de " + texto + ". Cambia la opción para entrar."))
        .andExpect(request().sessionAttributeDoesNotExist("usuarioId"))
        .andExpect(content().string(containsString("value=\"" + elegido + "\" checked=\"checked\"")));

    //Ahora cambia la opcion y ya si entra
    mockMvc.perform(entrarComo(suyo, CONTRASENA))
        .andExpect(redirectedUrl("/"))
        .andExpect(request().sessionAttribute("rol", suyo));

  }

  //Si no sabe la contraseña no se le dice de que es la cuenta
  @Test
  void testConLaContrasenaMalNoSeDiceElRol() throws Exception
  {

    usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);

    mockMvc.perform(entrarComo("INQUILINO", "otraContrasena"))
        .andExpect(status().isOk())
        .andExpect(model().attribute("error", "El email o la contraseña no son correctos."));

  }

  @Test
  void testTrasRegistrarsePropietarioYaSaleElegido() throws Exception
  {

    var resultado = mockMvc.perform(post("/propietarios/registro")
            .param("email", "eva@example.com").param("nombre", "Eva").param("apellidos", "Díaz")
            .param("tipoDocumento", "DNI").param("numeroDocumento", "87654321X").param("contrasena", CONTRASENA))
        .andExpect(redirectedUrl("/"))
        .andReturn();

    mockMvc.perform(get("/").flashAttrs(resultado.getFlashMap()))
        .andExpect(content().string(containsString("value=\"PROPIETARIO\" checked=\"checked\"")));

  }
}