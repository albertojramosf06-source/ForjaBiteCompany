package es.uclm.rental_platform.service;

import es.uclm.rental_platform.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:usuarios_service_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class RegistroCorreoTests
{

  private static final String CLAVE_PRUEBA = "ejemplo123";

  @Autowired
  private UsuarioService servicio;

  @Autowired
  private UsuarioRepository usuarios;

  @ParameterizedTest
  @ValueSource(ints = {254, 255})
  void testAdmiteCorreosHastaElMaximo(int longitud)
  {
    String etiqueta = "a".repeat(63);
    String prefijo = "u@" + (etiqueta + ".").repeat(3);
    String email = prefijo + "b".repeat(longitud - prefijo.length());
    assertEquals(longitud, email.length(), "El dato debe tener la longitud del límite probado");
    var usuario = servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678Z", CLAVE_PRUEBA);
    assertEquals(email, usuario.getEmail(), "El registro debe conservar el correo válido completo");
  }

  @Test
  void testConservaPuntosYSignoMasAlNormalizar()
  {
    var usuario = servicio.registrarPropietario(" Ana.Gil+Casa@MI-DOMINIO.ES ", "Ana", "Gil",
        "DNI", "ES", "12345678Z", CLAVE_PRUEBA);
    assertEquals("ana.gil+casa@mi-dominio.es", usuario.getEmail(),
        "Se normalizan mayúsculas y espacios sin perder el alias");
  }

  @ParameterizedTest
  @ValueSource(strings = {"a.@ejemplo.es", ".a@ejemplo.es", "a..b@ejemplo.es", "a@ejemplo.es.",
      "a@ejemplo..es", "a@-ejemplo.es", "a@ejemplo-.es", "a@ejemplo", "a@@ejemplo.es"})
  void testRechazaSeparadoresYDominiosInvalidos(String email)
  {
    var error = assertThrows(FormularioException.class, () ->
        servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678Z", CLAVE_PRUEBA),
        "El formato incorrecto debe impedir el registro");
    assertEquals("Introduce un email válido, por ejemplo nombre@dominio.com.", error.getErrores().get("email"),
        "El aviso de formato debe asociarse al correo");
    assertEquals(0, usuarios.count(), "No se debe guardar un correo inválido");
  }

  @Test
  void testRechazaCorreoLargoSinPerderElErrorDelDni()
  {
    String email = "a.".repeat(10000) + "a@ejemplo.es";
    var error = assertThrows(FormularioException.class, () ->
        servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678A", CLAVE_PRUEBA),
        "El formulario debe rechazar los dos datos incorrectos");
    assertEquals("El email no puede superar 255 caracteres.", error.getErrores().get("email"),
        "El error de longitud prevalece sobre el de formato");
    assertEquals("El DNI debe tener ocho cifras y una letra de control correcta.",
        error.getErrores().get("numeroDocumento"), "También se debe mostrar el error de DNI");
    assertEquals(0, usuarios.count(), "Los errores simultáneos deben impedir el alta");
  }
}
