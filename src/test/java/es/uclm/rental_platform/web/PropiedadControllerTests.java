package es.uclm.rental_platform.web;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.repository.PropiedadRepository;
import java.math.BigDecimal;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:propiedades_test;DB_CLOSE_ON_EXIT=FALSE")
class PropiedadControllerTests
{
  private static final String NUEVA = "/propiedades/nueva";
  @Autowired private WebApplicationContext contexto;
  @Autowired private PropiedadRepository propiedades;
  @Autowired private UsuarioRepository usuarios;
  @Autowired private UsuarioService servicio;
  private MockMvc web;
  private Long propietario;

  @BeforeEach
  void preparar()
  {
    web = MockMvcBuilders.webAppContextSetup(contexto).build();
    propiedades.deleteAll();
    usuarios.deleteAll();
    propietario = servicio.registrarPropietario("eva@example.com", "Eva", "Díaz",
        "DNI", "ES", "12345678Z", "secreta123").getId();
  }

  @Test
  void testMostrarListadoVacioSinEnlacesDeDetalle() throws Exception
  {
    web.perform(get("/alojamientos"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Aún no hay alojamientos publicados.")))
        .andExpect(content().string(not(containsString("Ver detalle"))));
  }

  @Test
  void testEnlazarCadaOfertaYMostrarSoloElDetalleSolicitado() throws Exception
  {
    var titular = usuarios.findById(propietario).orElseThrow();
    String descripcion = "Casa junto al río. ".repeat(10) + "Terraza privada.";
    var casa = propiedades.save(new Propiedad(titular, "Casa del río", "Toledo",
        descripcion, new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
    var habitacion = propiedades.save(new Propiedad(titular, "Habitación norte", "Talavera",
        "Con vistas", new BigDecimal("30.00"), "HABITACION", "CONFIRMACION"));

    web.perform(get("/alojamientos"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/propiedades/" + casa.getId() + "\"")))
        .andExpect(content().string(containsString("href=\"/propiedades/" + habitacion.getId() + "\"")))
        .andExpect(content().string(not(containsString("Terraza privada."))))
        .andExpect(content().string(not(containsString("Aún no hay alojamientos publicados."))));
    web.perform(get("/propiedades/{id}", casa.getId()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Casa del río")))
        .andExpect(content().string(containsString("Toledo")))
        .andExpect(content().string(containsString(descripcion)))
        .andExpect(content().string(containsString("75,50 €")))
        .andExpect(content().string(containsString("Vivienda completa")))
        .andExpect(content().string(containsString("Reserva inmediata")))
        .andExpect(content().string(not(containsString("Habitación norte"))))
        .andExpect(content().string(not(containsString(titular.getEmail()))));
    web.perform(get("/propiedades/{id}", habitacion.getId()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Habitación individual")))
        .andExpect(content().string(containsString("Con confirmación")))
        .andExpect(content().string(not(containsString("Casa del río"))));
  }

  @Test
  void testInformarDeInmuebleInexistenteYPermitirVolverAlListado() throws Exception
  {
    web.perform(get("/propiedades/99999"))
        .andExpect(status().isNotFound())
        .andExpect(content().string(containsString("Alojamiento no encontrado")))
        .andExpect(content().string(containsString("href=\"/alojamientos\"")));
  }

  private MockHttpServletRequestBuilder anuncio(String tipo, String modalidad, String precio)
  {
    return post(NUEVA).param("titulo", "Casa del río").param("ubicacion", "Toledo")
        .param("descripcion", "Junto al puente").param("precio", precio)
        .param("tipo", tipo).param("modalidad", modalidad);
  }

  @ParameterizedTest
  @CsvSource({"VIVIENDA,INMEDIATA,Vivienda completa,Reserva inmediata",
        "HABITACION,CONFIRMACION,Habitación individual,Con confirmación"})
  void testPublicarComoPropietarioYMostrarAlVisitante(String tipo, String modalidad,
                         String alojamiento, String reserva) throws Exception
  {
    var sesion = new MockHttpSession();
    web.perform(post("/iniciar-sesion").session(sesion)
            .param("email", "eva@example.com").param("contrasena", "secreta123"))
        .andExpect(redirectedUrl("/"));
    web.perform(get("/").session(sesion))
        .andExpect(content().string(containsString("Eva")))
        .andExpect(content().string(containsString(NUEVA)))
        .andExpect(content().string(not(containsString("Crear mi usuario"))));
    web.perform(get(NUEVA).session(sesion)).andExpect(status().isOk())
        .andExpect(content().string(containsString("Cerrar sesión")));
    web.perform(anuncio(tipo, modalidad, "75.50").session(sesion).param("propietarioId", "999"))
        .andExpect(redirectedUrl("/"));
    assertEquals(1, propiedades.count(), "Publicar debe crear un solo anuncio");
    var guardada = propiedades.findAll().get(0);
    assertNotNull(guardada.getId(), "La propiedad necesita un identificador");
    assertEquals(propietario, guardada.getPropietario().getId(), "El titular debe ser el propietario autenticado");
    web.perform(post("/cerrar-sesion").session(sesion)).andExpect(redirectedUrl("/"));
    assertTrue(sesion.isInvalid(), "La sesión inválida debe quedar cerrada");
    web.perform(get("/alojamientos")).andExpect(content().string(containsString("Casa del río")))
        .andExpect(content().string(containsString("Toledo")))
        .andExpect(content().string(containsString("75,50 €")))
        .andExpect(content().string(containsString(alojamiento)))
        .andExpect(content().string(containsString(reserva)))
        .andExpect(content().string(not(containsString(NUEVA))));
  }

  @ParameterizedTest
  @CsvSource({"titulo,101,El título,100", "ubicacion,101,La ubicación,100",
      "descripcion,1001,La descripción,1000", "titulo,0,El título,100"})
  void testRechazarTextoFueraDeLimites(String campo, int longitud, String etiqueta, int limite) throws Exception
  {
    var peticion = anuncio("VIVIENDA", "INMEDIATA", "50").sessionAttr("usuarioId", propietario);
    // Sustituir solo el dato bajo prueba y mantener válidos los demás.
    web.perform(peticion.with(request ->
    {
      request.setParameter(campo, "a".repeat(longitud));
      return request;
    })).andExpect(model().attribute("error",
        etiqueta + " debe tener entre 1 y " + limite + " caracteres."));
    assertEquals(0, propiedades.count(), "El texto fuera de límites impide publicar");
  }

  @Test
  void testAceptarMaximosDeTextoYPrecioMinimo() throws Exception
  {
    web.perform(post(NUEVA).sessionAttr("usuarioId", propietario)
            .param("titulo", "a".repeat(100)).param("ubicacion", "b".repeat(100))
            .param("descripcion", "c".repeat(1000)).param("precio", "0.01")
            .param("tipo", "HABITACION").param("modalidad", "INMEDIATA"))
        .andExpect(redirectedUrl("/"));
    var guardada = propiedades.findAll().get(0);
    assertEquals("0.01", guardada.getPrecio().toPlainString(), "Se admite el precio mínimo de un céntimo");
    assertEquals(1000, guardada.getDescripcion().length(), "La descripción debe conservar sus mil caracteres");
  }

  @Test
  void testVisitanteNoPuedePublicarInclusoEnviandoId() throws Exception
  {
    web.perform(get(NUEVA)).andExpect(redirectedUrl("/iniciar-sesion"));
    web.perform(anuncio("VIVIENDA", "INMEDIATA", "50").param("usuarioId", propietario.toString()))
        .andExpect(redirectedUrl("/iniciar-sesion"));
    assertEquals(0, propiedades.count(), "Un visitante no puede publicar");
  }

  @Test
  void testInquilinoNoPuedePublicarAunqueLaSesionIndiqueOtroRol() throws Exception
  {
    var usuario = servicio.registrarUsuario("ana@example.com", "Ana", "Gil",
        "DNI", "ES", "00000000T", "secreta123");
    var sesion = new MockHttpSession();
    sesion.setAttribute("usuarioId", usuario.getId());
    sesion.setAttribute("rol", "PROPIETARIO");
    web.perform(get(NUEVA).session(sesion)).andExpect(status().isForbidden());
    web.perform(anuncio("VIVIENDA", "INMEDIATA", "50").session(sesion))
        .andExpect(status().isForbidden());
    assertEquals(0, propiedades.count(), "Un inquilino no puede suplantar al propietario");
  }

  @Test
  void testGuardarPrecioConComaSinPerderCentimos() throws Exception
  {
    web.perform(anuncio("VIVIENDA", "INMEDIATA", "75,50").sessionAttr("usuarioId", propietario))
        .andExpect(redirectedUrl("/"));
    assertEquals(1, propiedades.count(), "El precio con coma permite guardar el anuncio");
    assertEquals("75.50", propiedades.findAll().get(0).getPrecio().toPlainString(),
        "Se deben conservar los céntimos");
  }

  @Test
  void testCerrarSesionInvalidaLaSesionDelPropietario() throws Exception
  {
    var sesion = new MockHttpSession();
    web.perform(post("/iniciar-sesion").session(sesion)
            .param("email", "eva@example.com").param("contrasena", "secreta123"))
        .andExpect(request().sessionAttribute("usuarioId", propietario));
    web.perform(post("/cerrar-sesion").session(sesion))
        .andExpect(redirectedUrl("/"));
    assertTrue(sesion.isInvalid(), "Cerrar sesión invalida el acceso del propietario");
  }

  @ParameterizedTest
  @CsvSource({"VIVIENDA,INMEDIATA,0,El precio debe ser mayor que cero.",
      "VIVIENDA,INMEDIATA,1.005,Introduce un precio de hasta ocho cifras y dos decimales.",
      "VIVIENDA,INMEDIATA,100000000,Introduce un precio de hasta ocho cifras y dos decimales.",
      "OTRO,INMEDIATA,50,Selecciona un tipo de alojamiento.",
      "VIVIENDA,OTRA,50,Selecciona una modalidad de reserva."})
  void testRechazarDatosInvalidosSinPerderElFormulario(String tipo, String modalidad,
                          String precio, String mensaje) throws Exception
  {
    web.perform(anuncio(tipo, modalidad, precio).sessionAttr("usuarioId", propietario))
        .andExpect(model().attribute("error", mensaje))
        .andExpect(content().string(containsString("value=\"Casa del río\"")))
        .andExpect(content().string(containsString(">Junto al puente</textarea>")));
    assertEquals(0, propiedades.count(), "Los datos incorrectos no deben crear un anuncio");
  }
}