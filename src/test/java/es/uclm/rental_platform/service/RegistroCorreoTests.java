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
class RegistroCorreoTests {

    private static final String CLAVE_PRUEBA = "ejemplo123";

    @Autowired
    private UsuarioService servicio;

    @Autowired
    private UsuarioRepository usuarios;

    @ParameterizedTest
    @ValueSource(ints = {254, 255})
    void admiteCorreosHastaElMaximo(int longitud) {
        String etiqueta = "a".repeat(63);
        String prefijo = "u@" + (etiqueta + ".").repeat(3);
        String email = prefijo + "b".repeat(longitud - prefijo.length());
        assertEquals(longitud, email.length());
        var usuario = servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678Z", CLAVE_PRUEBA);
        assertEquals(email, usuario.getEmail());
    }

    @Test
    void conservaPuntosYSignoMasAlNormalizar() {
        var usuario = servicio.registrarPropietario(" Ana.Gil+Casa@MI-DOMINIO.ES ", "Ana", "Gil",
                "DNI", "ES", "12345678Z", CLAVE_PRUEBA);
        assertEquals("ana.gil+casa@mi-dominio.es", usuario.getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.@ejemplo.es", ".a@ejemplo.es", "a..b@ejemplo.es", "a@ejemplo.es.",
            "a@ejemplo..es", "a@-ejemplo.es", "a@ejemplo-.es", "a@ejemplo", "a@@ejemplo.es"})
    void rechazaSeparadoresYDominiosInvalidos(String email) {
        var error = assertThrows(FormularioException.class, () ->
                servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678Z", CLAVE_PRUEBA));
        assertEquals("Introduce un email válido, por ejemplo nombre@dominio.com.", error.getErrores().get("email"));
        assertEquals(0, usuarios.count());
    }

    @Test
    void rechazaCorreoLargoSinPerderElErrorDelDni() {
        String email = "a.".repeat(10000) + "a@ejemplo.es";
        var error = assertThrows(FormularioException.class, () ->
                servicio.registrarUsuario(email, "Ana", "Gil", "DNI", "ES", "12345678A", CLAVE_PRUEBA));
        assertEquals("El email no puede superar 255 caracteres.", error.getErrores().get("email"));
        assertEquals("El DNI debe tener ocho cifras y una letra de control correcta.",
                error.getErrores().get("numeroDocumento"));
        assertEquals(0, usuarios.count());
    }
}
