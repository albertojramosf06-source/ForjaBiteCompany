package es.uclm.rental_platform.service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap; //Añadido nuevo para #65
import java.util.Locale; //Añadido nuevo para #12
import java.util.Map; //Añadido nuevo para #65
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; //Añadido nuevo para #12
import org.springframework.stereotype.Service;

import es.uclm.rental_platform.domain.DocumentoIdentidad;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private static final int MAX_EMAIL = 255;
    private static final int MAX_PARTE_LOCAL = 64;
    private static final int MAX_NOMBRE = 255;
    private static final int MAX_DOCUMENTO = 32;
    private static final int MIN_CONTRASENA = 8;
    private static final int MAX_BYTES_BCRYPT = 72;
    private static final int CIFRAS_DNI = 8;
    private static final Pattern BLOQUE_LOCAL = Pattern.compile("[a-z0-9!#$%&'*+/=?^_`{|}~-]+");
    private static final Pattern ETIQUETA_DOMINIO = Pattern.compile("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?");
    private static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final String CAMPO_EMAIL = "email"; //Añadido nuevo para #65, se repetian mucho
    private static final String CAMPO_DOCUMENTO = "numeroDocumento";
    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); //Añadido nuevo para #12

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario registrarUsuario(String email, String nombre, String apellidos,
                                   String tipoDocumento, String paisEmisor, String numeroDocumento,
                                   String contrasena) { //Añadido nuevo para #12
        DocumentoIdentidad documento = new DocumentoIdentidad(tipoDocumento, paisEmisor, numeroDocumento);
        return registrar(email, nombre, apellidos, documento, "INQUILINO", contrasena);
    }
    //Linea añadida para #11, además del rol inquilino para registrar usuario, y el rol propietario
    public Usuario registrarPropietario(String email, String nombre, String apellidos,
                                        String tipoDocumento, String paisEmisor, String numeroDocumento,
                                        String contrasena) { //Añadido nuevo para #12
        DocumentoIdentidad documento = new DocumentoIdentidad(tipoDocumento, paisEmisor, numeroDocumento);
        return registrar(email, nombre, apellidos, documento, "PROPIETARIO", contrasena);
    }

    // Inquilinos y propietarios comparten las mismas validaciones; solo cambia el rol.
    private Usuario registrar(String email, String nombre, String apellidos,
                              DocumentoIdentidad documento, String rol, String contrasena) {
        String tipoDocumento = documento.tipo();
        String paisEmisor = documento.paisEmisor();
        String numeroDocumento = documento.numero();

        //Cambiado para #65: antes se paraba en el primer error, ahora se apuntan todos y salen a la vez
        Map<String, String> errores = new LinkedHashMap<>();

        comprobarVacio(errores, CAMPO_EMAIL, email);
        comprobarVacio(errores, "contrasena", contrasena);
        comprobarVacio(errores, "nombre", nombre);
        comprobarVacio(errores, "apellidos", apellidos);
        comprobarVacio(errores, "tipoDocumento", tipoDocumento);
        comprobarVacio(errores, CAMPO_DOCUMENTO, numeroDocumento);

        email = limpiar(email).toLowerCase(Locale.ROOT);
        nombre = limpiar(nombre);
        apellidos = limpiar(apellidos);
        numeroDocumento = limpiar(numeroDocumento).toUpperCase(Locale.ROOT);

        comprobarLongitud(errores, CAMPO_EMAIL, email, MAX_EMAIL, "El email");
        comprobarLongitud(errores, "nombre", nombre, MAX_NOMBRE, "El nombre");
        comprobarLongitud(errores, "apellidos", apellidos, MAX_NOMBRE, "Los apellidos");
        comprobarLongitud(errores, CAMPO_DOCUMENTO, numeroDocumento, MAX_DOCUMENTO, "El documento");
        if (!errores.containsKey(CAMPO_EMAIL) && !emailValido(email)) {
            errores.putIfAbsent(CAMPO_EMAIL, "Introduce un email válido, por ejemplo nombre@dominio.com.");
        }
        //Añadido nuevo para #12: BCrypt solo admite hasta 72 bytes (la ñ y las tildes ocupan 2 por eso no las he puesto)
        if (!estaVacio(contrasena) && (contrasena.length() < MIN_CONTRASENA || contrasena.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_BCRYPT)) {
            errores.putIfAbsent("contrasena", "La contraseña debe tener entre 8 y 72 caracteres.");
        }

        paisEmisor = validarDocumento(errores, tipoDocumento, paisEmisor, numeroDocumento);

        if (!errores.containsKey(CAMPO_EMAIL) && usuarioRepository.existsByEmailIgnoreCase(email)) {
            errores.putIfAbsent(CAMPO_EMAIL, "Ya existe un usuario con ese email.");
        }
        if (usuarioRepository.existsByTipoDocumentoAndPaisEmisorAndNumeroDocumento(
                tipoDocumento, paisEmisor, numeroDocumento)) {
            errores.putIfAbsent(CAMPO_DOCUMENTO, "Ya existe un usuario con ese documento y país emisor.");
        }
        //Añadido nuevo para #65
        if (!errores.isEmpty()) {
            throw new FormularioException(errores);
        }
        DocumentoIdentidad normalizado = new DocumentoIdentidad(tipoDocumento, paisEmisor, numeroDocumento);
        return usuarioRepository.saveAndFlush(new Usuario(email, nombre, apellidos, normalizado, rol,
                passwordEncoder.encode(contrasena)));
    }

    private boolean emailValido(String email) {
        int arroba = email.indexOf('@');
        if (arroba < 1 || arroba > MAX_PARTE_LOCAL || arroba != email.lastIndexOf('@')) {
            return false;
        }
        // Con -1 se conservan los segmentos vacíos, incluidos los de un punto final.
        String[] local = email.substring(0, arroba).split("\\.", -1);
        String[] dominio = email.substring(arroba + 1).split("\\.", -1);
        return dominio.length >= 2 && bloquesValidos(local, BLOQUE_LOCAL)
                && bloquesValidos(dominio, ETIQUETA_DOMINIO);
    }

    private boolean bloquesValidos(String[] bloques, Pattern patron) {
        for (String bloque : bloques) {
            if (!patron.matcher(bloque).matches()) {
                return false;
            }
        }
        return true;
    }

    private String validarDocumento(Map<String, String> errores, String tipoDocumento, String paisEmisor, String numeroDocumento) {
        if ("DNI".equals(tipoDocumento)) {
            paisEmisor = "ES";
            if (!numeroDocumento.matches("\\d{8}[A-Z]")
                    || LETRAS_DNI.charAt(Integer.parseInt(numeroDocumento.substring(0, CIFRAS_DNI)) % LETRAS_DNI.length())
                    != numeroDocumento.charAt(CIFRAS_DNI)) {
                errores.putIfAbsent(CAMPO_DOCUMENTO, "El DNI debe tener ocho cifras y una letra de control correcta.");
            }
        } else if ("PASAPORTE".equals(tipoDocumento)) {
            if (estaVacio(paisEmisor)) {
                errores.put("paisEmisor", "Selecciona el país emisor del pasaporte.");
            }
            paisEmisor = limpiar(paisEmisor).toUpperCase(Locale.ROOT);
            if (!Arrays.asList(Locale.getISOCountries()).contains(paisEmisor)) {
                errores.putIfAbsent("paisEmisor", "Selecciona un país emisor válido.");
            }
            // Regla básica del proyecto, no una validación oficial por país.
            if (!numeroDocumento.matches("[A-Z0-9]{1,32}")) {
                errores.putIfAbsent(CAMPO_DOCUMENTO, "El pasaporte debe contener entre 1 y 32 letras o cifras, sin espacios ni signos.");
            }
        } else {
            errores.putIfAbsent("tipoDocumento", "Selecciona DNI español o pasaporte.");
        }
        return paisEmisor;
    }


    //Añadido nuevo para #12
    public Usuario iniciarSesion(String email, String contrasena) {
        if (estaVacio(email) || estaVacio(contrasena)) {
            throw new IllegalArgumentException("Introduce tu email y tu contraseña.");
        }
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.strip()).orElse(null);
        if (usuario == null || contrasena.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_BCRYPT
                || !passwordEncoder.matches(contrasena, usuario.getContrasena())) {
            throw new IllegalArgumentException("El email o la contraseña no son correctos.");
        }
        return usuario;
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    //Añadido nuevo para #65
    private void comprobarVacio(Map<String, String> errores, String campo, String valor) {
        if (estaVacio(valor)) {
            errores.put(campo, "Todos los campos son obligatorios.");
        }
    }

    //Añadido nuevo para #65: como ya no se para en el primer error puede llegar a null
    private String limpiar(String valor) {
        if (valor == null) return "";
        return valor.strip();
    }

    private void comprobarLongitud(Map<String, String> errores, String campo, String valor, int maximo, String nombre) {
        if (valor.length() > maximo) {
            errores.put(campo, nombre + " no puede superar " + maximo + " caracteres.");
        }
    }
}