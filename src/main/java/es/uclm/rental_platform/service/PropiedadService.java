package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PropiedadService {
    private static final int MAX_TITULO = 100;
    private static final int MAX_UBICACION = 100;
    private static final int MAX_DESCRIPCION = 1000;

    private final UsuarioRepository usuarios;
    private final PropiedadRepository propiedades;
    private final ReservaService reservas;

    public PropiedadService(UsuarioRepository usuarios, PropiedadRepository propiedades, ReservaService reservas) {
        this.usuarios = usuarios;
        this.propiedades = propiedades;
        this.reservas = reservas;
    }

    public List<Propiedad> listar() {
        return propiedades.findAll(Sort.by("id").descending());
    }

    /**
     * Búsqueda de alojamientos (#4). Cada filtro es opcional.
     * Las fechas se validan con las mismas reglas que la reserva (#60) y un alojamiento
     * solo aparece si está libre durante todo el periodo, según ReservaService.estaLibre.
     */
    public List<Propiedad> buscar(String destino, String tipo, String entrada, String salida) {
        String lugar = destino.strip();
        if (!tipo.isEmpty() && !"VIVIENDA".equals(tipo) && !"HABITACION".equals(tipo)) {
            throw new IllegalArgumentException("Selecciona un tipo de alojamiento.");
        }
        boolean conFechas = !entrada.isBlank() || !salida.isBlank();
        LocalDate fechaEntrada = null;
        LocalDate fechaSalida = null;
        if (conFechas) {
            fechaEntrada = reservas.leerFecha(entrada);
            fechaSalida = reservas.leerFecha(salida);
            reservas.comprobarFechas(fechaEntrada, fechaSalida);
        }

        List<Propiedad> encontradas = tipo.isEmpty()
                ? propiedades.findByUbicacionContainingIgnoreCaseOrderByIdDesc(lugar)
                : propiedades.findByUbicacionContainingIgnoreCaseAndTipoOrderByIdDesc(lugar, tipo);
        if (!conFechas) {
            return encontradas;
        }
        LocalDate desde = fechaEntrada;
        LocalDate hasta = fechaSalida;
        return encontradas.stream()
                .filter(propiedad -> reservas.estaLibre(propiedad.getId(), desde, hasta))
                .toList();
    }

    public Optional<Propiedad> buscarPorId(Long id) {
        return propiedades.findById(id);
    }

    public Usuario exigirPropietario(Long usuarioId) {
        return usuarios.findById(usuarioId)
                .filter(usuario -> "PROPIETARIO".equals(usuario.getRol()))
                .orElseThrow(() -> new SecurityException("Solo los propietarios pueden publicar."));
    }

    public void publicar(Long usuarioId, String titulo, String ubicacion, String descripcion,
                         String precio, String tipo, String modalidad) {
        Usuario propietario = exigirPropietario(usuarioId);
        validarTexto(titulo, MAX_TITULO, "El título");
        validarTexto(ubicacion, MAX_UBICACION, "La ubicación");
        validarTexto(descripcion, MAX_DESCRIPCION, "La descripción");
        if (!"VIVIENDA".equals(tipo) && !"HABITACION".equals(tipo)) {
            throw new IllegalArgumentException("Selecciona un tipo de alojamiento.");
        }
        if (!"INMEDIATA".equals(modalidad) && !"CONFIRMACION".equals(modalidad)) {
            throw new IllegalArgumentException("Selecciona una modalidad de reserva.");
        }
        if (!precio.matches("\\d{1,8}([.,]\\d{1,2})?")) {
            throw new IllegalArgumentException("Introduce un precio de hasta ocho cifras y dos decimales.");
        }
        BigDecimal importe = new BigDecimal(precio.replace(',', '.'));
        if (importe.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        propiedades.save(new Propiedad(propietario, titulo.strip(), ubicacion.strip(),
                descripcion.strip(), importe, tipo, modalidad));
    }

    private void validarTexto(String texto, int limite, String campo) {
        if (texto.isBlank() || texto.length() > limite) {
            throw new IllegalArgumentException(campo + " debe tener entre 1 y " + limite + " caracteres.");
        }
    }
}
