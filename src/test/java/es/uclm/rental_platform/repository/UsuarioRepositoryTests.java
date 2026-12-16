package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.DocumentoIdentidad;
import es.uclm.rental_platform.domain.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
// Añadido nuevo para #12
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:usuarios_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class UsuarioRepositoryTests
{

  //Añadido nuevo para #12
  private static final String CONTRASENA = "contrasenaCifrada";

  @Autowired
  private UsuarioRepository usuarioRepository;

  @Autowired
  private EntityManager entityManager;

  @Test
  void testGuardarYRecuperarUsuario()
  {
    //Añadido para #11: ''inquilino
    Usuario usuario = new Usuario("ana@example.com", "Ana", "García López", new DocumentoIdentidad("DNI", "ES",
        "12345678Z"), "INQUILINO", CONTRASENA);

    Usuario guardado = usuarioRepository.saveAndFlush(usuario);
    Long id = guardado.getId();
    assertNotNull(id, "JPA debe asignar un identificador");

    // Vaciar la caché de JPA obliga a recuperar los datos desde H2.
    entityManager.clear();
    Usuario recuperado = usuarioRepository.findById(id).orElseThrow();

    assertEquals(id, recuperado.getId(), "La consulta debe recuperar la misma cuenta");
    assertEquals("ana@example.com", recuperado.getEmail(), "Correo guardado");
    assertEquals("Ana", recuperado.getNombre(), "Nombre guardado");
    assertEquals("García López", recuperado.getApellidos(), "Apellidos completos");
    assertEquals("12345678Z", recuperado.getNumeroDocumento(), "Número de documento recuperado");
  }

  @Test
  void testBaseDeDatosImpideEmailRepetido()
  {
    //Añadido para #11: ''inquilino
    usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García", new DocumentoIdentidad("DNI",
        "ES", "12345678Z"), "INQUILINO", CONTRASENA));
    org.junit.jupiter.api.Assertions.assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
        () -> usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Otra", "Persona",
            new DocumentoIdentidad("DNI", "ES", "87654321X"), "INQUILINO", CONTRASENA)),
        "La base de datos debe impedir correos duplicados");
  }

  @Test
  void testBaseDeDatosImpideDocumentoRepetido()
  {
    //Añadido para #11: ''inquilino
    usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García",
        new DocumentoIdentidad("PASAPORTE", "FR", "AB12345"), "INQUILINO", CONTRASENA));
    org.junit.jupiter.api.Assertions.assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
        () -> usuarioRepository.saveAndFlush(new Usuario("otra@example.com", "Otra", "Persona",
            new DocumentoIdentidad("PASAPORTE", "FR", "AB12345"), "INQUILINO", CONTRASENA)),
        "Un pasaporte repetido del mismo país debe rechazarse");
  }


  @Test
  void testBaseDeDatosImpideDniRepetido()
  {
    //Añadido para #11: ''inquilino
    usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García", new DocumentoIdentidad("DNI",
        "ES", "12345678Z"), "INQUILINO", CONTRASENA));
    org.junit.jupiter.api.Assertions.assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
        () -> usuarioRepository.saveAndFlush(new Usuario("otra@example.com", "Otra", "Persona",
            new DocumentoIdentidad("DNI", "ES", "12345678Z"), "INQUILINO", CONTRASENA)), "El DNI debe ser único");
  }

  @Test
  //Añadido para #11
  void testGuardarYRecuperarPropietarioConSuRol()
  {
    Usuario guardado = usuarioRepository.saveAndFlush(
        new Usuario("pedro@example.com", "Pedro", "Sánchez", new DocumentoIdentidad("DNI", "ES", "12345678Z"),
            "PROPIETARIO", CONTRASENA));

    entityManager.clear();
    Usuario recuperado = usuarioRepository.findById(guardado.getId()).orElseThrow();

    assertEquals("pedro@example.com", recuperado.getEmail(), "Correo del propietario");
    assertEquals("PROPIETARIO", recuperado.getRol(), "El rol de propietario debe conservarse");
  }

  //Añadido nuevo para #12
  @Test
  void testBuscarUsuarioPorEmailSinDistinguirMayusculas()
  {
    usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García", new DocumentoIdentidad("DNI",
        "ES", "12345678Z"), "INQUILINO", CONTRASENA));

    Usuario encontrado = usuarioRepository.findByEmailIgnoreCase("ANA@example.com").orElseThrow();

    assertEquals("ana@example.com", encontrado.getEmail(), "La consulta debe ignorar mayúsculas");
    assertEquals(CONTRASENA, encontrado.getContrasena(), "La contraseña almacenada debe conservarse");
    assertTrue(usuarioRepository.findByEmailIgnoreCase("otra@example.com").isEmpty(),
        "Un correo inexistente no devuelve cuenta");
  }

}
