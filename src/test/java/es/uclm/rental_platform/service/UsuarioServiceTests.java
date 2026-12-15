package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals; //Añadido nuevo para #12
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.Map; //Añadido nuevo para #65
import java.util.Set; //Añadido nuevo para #65

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:usuarios_service_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class UsuarioServiceTests {

    //Añadido nuevo para #12
    private static final String CONTRASENA = "secreta123";

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void registrarUsuarioConDatosCorrectos() {
        Usuario usuario = usuarioService.registrarUsuario(
                "ana@example.com", "Ana", "García López", "DNI", "ES", "12345678Z", CONTRASENA);

        assertNotNull(usuario.getId());
        Usuario recuperado = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertEquals("ana@example.com", recuperado.getEmail());
        assertEquals("Ana", recuperado.getNombre());
        assertEquals("García López", recuperado.getApellidos());
        assertEquals("12345678Z", recuperado.getNumeroDocumento());
    }

    @Test
    void rechazarCadaCampoObligatorioVacio() {
        String[] valoresVacios = {null, "", "   "};
        //De la S6
        String mensaje = "Todos los campos son obligatorios.";

        for (String valorVacio : valoresVacios) {
            //De la S6
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarUsuario(valorVacio, "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarUsuario("ana@example.com", valorVacio, "García", "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarUsuario("ana@example.com", "Ana", valorVacio, "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", valorVacio, CONTRASENA));
            assertEquals(mensaje, error.getMessage());
        }

        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void rechazarEmailDuplicado() {
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario("ana@example.com", "Otra", "Persona", "DNI", "ES", "87654321X", CONTRASENA));

        assertEquals("Ya existe un usuario con ese email.", error.getMessage());
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void normalizarEmailNombreYDocumento() {
        Usuario usuario = usuarioService.registrarUsuario(
                "  ANA@Example.COM  ", "  Ana  ", " O'Neill-García ", "DNI", "", " 12345678z ", CONTRASENA);
        assertEquals("ana@example.com", usuario.getEmail());
        assertEquals("Ana", usuario.getNombre());
        assertEquals("O'Neill-García", usuario.getApellidos());
        assertEquals("12345678Z", usuario.getNumeroDocumento());
        assertEquals("ES", usuario.getPaisEmisor());
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                "ANA@EXAMPLE.COM", "Otra", "Persona", "DNI", "ES", "87654321X", CONTRASENA));
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void rechazarEmailsMalFormados() {
        for (String email : new String[]{"ana", "ana@", "@example.com", "ana@@example.com",
                "ana a@example.com", "ana..a@example.com", "ana@-dominio.com", "ana@example.com."}) {
            assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                    email, "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA));
        }
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void respetarLimitesDeNombreYApellidos() {
        //Cambiado para #57: los textos se preparan antes y se mira que no se guarda nada más
        String nombreLargo = "a".repeat(256);
        String apellidosLargos = "b".repeat(256);
        Usuario usuario = usuarioService.registrarUsuario("ana@example.com", "a".repeat(255),
                "b".repeat(255), "DNI", "ES", "12345678Z", CONTRASENA);
        assertEquals(255, usuario.getNombre().length());
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                "otra@example.com", nombreLargo, "García", "DNI", "ES", "87654321X", CONTRASENA));
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                "otra@example.com", "Ana", apellidosLargos, "DNI", "ES", "87654321X", CONTRASENA));
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void rechazarEmailDemasiadoLargo() {
        //Cambiado para #57: los emails se preparan antes del assertThrows
        String emailLargo = "a".repeat(256) + "@example.com";
        String localLargo = "a".repeat(65) + "@example.com";

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                emailLargo, "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA));
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                localLargo, "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA));
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void rechazarDniIncorrecto() { //Cambiado para #57: antes iba junto con el DNI duplicado
        String mensaje = "El DNI debe tener ocho cifras y una letra de control correcta.";

        for (String dni : new String[]{"12345678A", "1234567Z", "123456789Z", "X1234567L", "1234 678Z"}) {
            assertEquals(Map.of("numeroDocumento", mensaje),
                    erroresDe("ana@example.com", "Ana", "DNI", "ES", dni, CONTRASENA));
        }
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void rechazarDniDuplicado() { //Añadido nuevo para #57
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        // Aunque mande otro país, el DNI siempre es de España y tiene que salir repetido.
        assertEquals(Map.of("numeroDocumento", "Ya existe un usuario con ese documento y país emisor."),
                erroresDe("otra@example.com", "Otra", "DNI", "FR", "12345678z", CONTRASENA));
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void pasaporteNormalizadoYUnicoPorPais() {
        Usuario usuario = usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "PASAPORTE", "fr", " ab12345 ", CONTRASENA);
        assertEquals("AB12345", usuario.getNumeroDocumento());
        assertEquals("FR", usuario.getPaisEmisor());
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                "otra@example.com", "Otra", "Persona", "PASAPORTE", "FR", "ab12345", CONTRASENA));
        usuarioService.registrarUsuario("otra@example.com", "Otra", "Persona", "PASAPORTE", "DE", "AB12345", CONTRASENA);
        assertEquals(2, usuarioRepository.count());
    }

    @Test
    void rechazarPasaporteSinPaisOConCaracteresInvalidos() {
        //Cambiado para #57: cada fallo tiene que salir en su campo y con su mensaje
        for (String pais : new String[]{null, "", "   "}) {
            assertEquals(Map.of("paisEmisor", "Selecciona el país emisor del pasaporte."),
                    erroresDe("ana@example.com", "Ana", "PASAPORTE", pais, "AB12345", CONTRASENA));
        }
        for (String pais : new String[]{"XX", "Francia"}) {
            assertEquals(Map.of("paisEmisor", "Selecciona un país emisor válido."),
                    erroresDe("ana@example.com", "Ana", "PASAPORTE", pais, "AB12345", CONTRASENA));
        }
        for (String numero : new String[]{"AB 123", "AB-123", "Á123"}) {
            assertEquals(Map.of("numeroDocumento", "El pasaporte debe contener entre 1 y 32 letras o cifras, sin espacios ni signos."),
                    erroresDe("ana@example.com", "Ana", "PASAPORTE", "FR", numero, CONTRASENA));
        }
        assertEquals(Map.of("numeroDocumento", "El documento no puede superar 32 caracteres."),
                erroresDe("ana@example.com", "Ana", "PASAPORTE", "FR", "A".repeat(33), CONTRASENA));
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void aceptarLimitesDePasaporte() { //Cambiado para #57: antes iba junto con el tipo desconocido
        usuarioService.registrarUsuario("a@example.com", "Ana", "García", "PASAPORTE", "FR", "A", CONTRASENA);
        usuarioService.registrarUsuario("b@example.com", "Ana", "García", "PASAPORTE", "FR", "B".repeat(32), CONTRASENA);
        assertEquals(2, usuarioRepository.count());
    }

    @Test
    void rechazarTipoDeDocumentoDesconocido() { //Añadido nuevo para #57
        assertEquals(Map.of("tipoDocumento", "Selecciona DNI español o pasaporte."),
                erroresDe("ana@example.com", "Ana", "NIE", "ES", "X1234567L", CONTRASENA));
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void aceptarEmailEnLimiteYRechazarElSiguienteCaracter() {
        String local = "a".repeat(64);
        String dominio = "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(62);
        String email = local + "@" + dominio;
        assertEquals(255, email.length());
        usuarioService.registrarUsuario(email, "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                email + "d", "Otra", "Persona", "DNI", "ES", "87654321X", CONTRASENA));
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void conservarCerosInicialesDelDni() {
        Usuario usuario = usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "00000000t", CONTRASENA);
        assertEquals("00000000T", usuario.getNumeroDocumento());
    }

    @Test
    void rechazarTipoDeDocumentoAusente() {
        for (String tipo : new String[]{null, "", "   "}) {
            assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(
                    "ana@example.com", "Ana", "García", tipo, "ES", "12345678Z", CONTRASENA));
        }
        assertEquals(0, usuarioRepository.count());
    }

    //Añadido para #11
    @Test
    void registrarPropietarioConDatosCorrectos() {
        Usuario propietario = usuarioService.registrarPropietario(
                "pedro@example.com", "Pedro", "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA);

        assertNotNull(propietario.getId());
        Usuario recuperado = usuarioRepository.findById(propietario.getId()).orElseThrow();
        assertEquals("pedro@example.com", recuperado.getEmail());
        assertEquals("Pedro", recuperado.getNombre());
        assertEquals("Sánchez", recuperado.getApellidos());
        assertEquals("PROPIETARIO", recuperado.getRol());
    }

    @Test
    void registrarUsuarioGuardaRolInquilino() {
        Usuario usuario = usuarioService.registrarUsuario(
                "ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        assertEquals("INQUILINO", usuario.getRol());
    }

    @Test
    void rechazarPropietarioConCampoObligatorioVacio() {
        String[] valoresVacios = {null, "", "   "};
        //Cambiado para #57: igual que la de usuarios, se mira también el mensaje
        String mensaje = "Todos los campos son obligatorios.";

        for (String valorVacio : valoresVacios) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarPropietario(valorVacio, "Pedro", "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarPropietario("pedro@example.com", valorVacio, "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarPropietario("pedro@example.com", "Pedro", valorVacio, "DNI", "ES", "12345678Z", CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.registrarPropietario("pedro@example.com", "Pedro", "Sánchez", "DNI", "ES", valorVacio, CONTRASENA));
            assertEquals(mensaje, error.getMessage());
        }

        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void rechazarPropietarioConEmailRepetido() {
        usuarioService.registrarPropietario("pedro@example.com", "Pedro", "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarPropietario("pedro@example.com", "Otro", "Persona", "DNI", "ES", "87654321X", CONTRASENA));

        assertEquals("Ya existe un usuario con ese email.", error.getMessage());
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void rechazarPropietarioConEmailDeInquilino() {
        // Sin doble rol hasta que responda el cliente (#15).
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarPropietario("ana@example.com", "Ana", "García", "PASAPORTE", "FR", "AB12345", CONTRASENA));

        assertEquals(1, usuarioRepository.count());
    }

    //Añadido nuevo para #12
    @Test
    void guardarContrasenaCifrada() {
        Usuario usuario = usuarioService.registrarUsuario(
                "ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        assertNotEquals(CONTRASENA, usuario.getContrasena());
    }

    //Añadido nuevo para #12
    @Test
    void rechazarContrasenaNoValidaAlRegistrar() {
        //Cambiado para #57: vacía y longitud son dos errores distintos, cada uno con su mensaje
        for (String contrasena : new String[]{null, "", "   "}) {
            assertEquals(Map.of("contrasena", "Todos los campos son obligatorios."),
                    erroresDe("ana@example.com", "Ana", "DNI", "ES", "12345678Z", contrasena));
        }
        // "ñ" ocupa 2 bytes: 37 eñes son 74 bytes y superan el límite de BCrypt.
        for (String contrasena : new String[]{"corta", "a".repeat(73), "ñ".repeat(37)}) {
            assertEquals(Map.of("contrasena", "La contraseña debe tener entre 8 y 72 caracteres."),
                    erroresDe("ana@example.com", "Ana", "DNI", "ES", "12345678Z", contrasena));
        }
        assertEquals(0, usuarioRepository.count());
    }

    //Añadido nuevo para #12
    @Test
    void aceptarContrasenaEnLosLimites() {
        usuarioService.registrarUsuario("a@example.com", "Ana", "García", "DNI", "ES", "12345678Z", "a".repeat(8));
        usuarioService.registrarUsuario("b@example.com", "Ana", "García", "DNI", "ES", "87654321X", "b".repeat(72));
        assertEquals(2, usuarioRepository.count());
    }

    @Test
    void rechazarContrasenaDeSieteCaracteresSinGuardarUsuario() {
        String contrasena = "abcdefg";

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                        "DNI", "ES", "12345678Z", contrasena));

        assertEquals("La contraseña debe tener entre 8 y 72 caracteres.", error.getMessage());
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void aceptarContrasenaDeOchoCaracteresYRecuperarUsuario() {
        Usuario usuario = usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "12345678Z", "abcdefgh");

        assertNotNull(usuario.getId());
        Usuario recuperado = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertEquals("ana@example.com", recuperado.getEmail());
        assertEquals("INQUILINO", recuperado.getRol());
        assertEquals(1, usuarioRepository.count());
    }

    @Test
    void aceptarContrasenaDeNueveCaracteresYRecuperarUsuario() {
        Usuario usuario = usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "12345678Z", "abcdefghi");

        assertNotNull(usuario.getId());
        Usuario recuperado = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertEquals("ana@example.com", recuperado.getEmail());
        assertEquals("INQUILINO", recuperado.getRol());
        assertEquals(1, usuarioRepository.count());
    }

    //Añadido nuevo para #12
    @Test
    void iniciarSesionConCredencialesCorrectas() {
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        Usuario usuario = usuarioService.iniciarSesion(" ANA@example.com ", CONTRASENA);

        assertEquals("ana@example.com", usuario.getEmail());
        assertEquals("INQUILINO", usuario.getRol());
    }

    //Añadido nuevo para #12
    @Test
    void propietarioIniciaSesionConSuRol() {
        usuarioService.registrarPropietario("pedro@example.com", "Pedro", "Sánchez", "DNI", "ES", "12345678Z", CONTRASENA);

        assertEquals("PROPIETARIO", usuarioService.iniciarSesion("pedro@example.com", CONTRASENA).getRol());
    }

    //Añadido nuevo para #12
    @Test
    void rechazarContrasenaIncorrecta() {
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                usuarioService.iniciarSesion("ana@example.com", "otraContrasena"));

        assertEquals("El email o la contraseña no son correctos.", error.getMessage());
    }

    @Test
    void rechazarContrasenaDemasiadoLargaAlIniciarSesion() {
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García",
                "DNI", "ES", "12345678Z", "a".repeat(72));
        String contrasenaLarga = "a".repeat(73); //Cambiado para #57: se prepara antes del assertThrows

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.iniciarSesion("ana@example.com", contrasenaLarga));

        assertEquals("El email o la contraseña no son correctos.", error.getMessage());
    }

    //Añadido nuevo para #12
    @Test
    void rechazarUsuarioNoRegistrado() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                usuarioService.iniciarSesion("nadie@example.com", CONTRASENA));

        assertEquals("El email o la contraseña no son correctos.", error.getMessage());
    }

    //Añadido nuevo para #12
    @Test
    void rechazarCredencialesVacias() {
        //Cambiado para #57: se mira el mensaje para no confundirlo con el de credenciales incorrectas
        String mensaje = "Introduce tu email y tu contraseña.";

        for (String vacio : new String[]{null, "", "   "}) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.iniciarSesion(vacio, CONTRASENA));
            assertEquals(mensaje, error.getMessage());
            error = assertThrows(IllegalArgumentException.class, () ->
                    usuarioService.iniciarSesion("ana@example.com", vacio));
            assertEquals(mensaje, error.getMessage());
        }
    }

    //Añadido nuevo para #65
    private Map<String, String> erroresDe(String email, String nombre, String tipoDocumento,
                                          String paisEmisor, String numeroDocumento, String contrasena) {
        FormularioException error = assertThrows(FormularioException.class, () ->
                usuarioService.registrarUsuario(email, nombre, "García", tipoDocumento, paisEmisor, numeroDocumento, contrasena));

        return error.getErrores();
    }

    @Test
    void salenTodosLosErroresALaVez() {
        Map<String, String> errores = erroresDe("ana", " ", "PASAPORTE", "XX", "AB-1", "corta");

        assertEquals(Set.of("email", "nombre", "paisEmisor", "numeroDocumento", "contrasena"), errores.keySet());
        assertEquals("Introduce un email válido, por ejemplo nombre@dominio.com.", errores.get("email"));
        assertEquals("Todos los campos son obligatorios.", errores.get("nombre"));
        assertEquals("Selecciona un país emisor válido.", errores.get("paisEmisor"));
        assertEquals(0, usuarioRepository.count());
    }

    @Test
    void soloSeMarcaElCampoQueEstaMal() {
        assertEquals(Set.of("numeroDocumento"), erroresDe("ana@example.com", "Ana", "DNI", "", "12345678A", CONTRASENA).keySet());
        assertEquals(Set.of("paisEmisor"), erroresDe("ana@example.com", "Ana", "PASAPORTE", "", "AB12345", CONTRASENA).keySet());
        assertEquals(Set.of("tipoDocumento"), erroresDe("ana@example.com", "Ana", "OTRO", "", "12345678Z", CONTRASENA).keySet());
        assertEquals(Set.of("contrasena"), erroresDe("ana@example.com", "Ana", "DNI", "", "12345678Z", null).keySet());
    }

    @Test
    void emailYDocumentoRepetidosSalenJuntos() {
        usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);

        Map<String, String> errores = erroresDe("ANA@example.com", "Otra", "DNI", "ES", "12345678z", CONTRASENA);

        assertEquals("Ya existe un usuario con ese email.", errores.get("email"));
        assertEquals("Ya existe un usuario con ese documento y país emisor.", errores.get("numeroDocumento"));
        assertEquals(1, usuarioRepository.count());
    }

}