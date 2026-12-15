package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PropiedadService {
    private final UsuarioRepository usuarios;
    private final PropiedadRepository propiedades;

    public PropiedadService(UsuarioRepository usuarios, PropiedadRepository propiedades) {
        this.usuarios = usuarios;
        this.propiedades = propiedades;
    }

    public List<Propiedad> listar() {
        return propiedades.findAll(Sort.by("id").descending());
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
        validarTexto(titulo, 100, "El título");
        validarTexto(ubicacion, 100, "La ubicación");
        validarTexto(descripcion, 1000, "La descripción");
        if (!"VIVIENDA".equals(tipo) && !"HABITACION".equals(tipo)) {
            throw new IllegalArgumentException("Selecciona un tipo de alojamiento.");
        }
        if (!"INMEDIATA".equals(modalidad) && !"CONFIRMACION".equals(modalidad)) {
            throw new IllegalArgumentException("Selecciona una modalidad de reserva.");
        }
        if (!precio.matches("[0-9]{1,8}([.,][0-9]{1,2})?")) {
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
