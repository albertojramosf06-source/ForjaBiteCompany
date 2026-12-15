package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Deseo;
import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.DeseoRepository;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

//Añadido nuevo para #64
@Service
public class DeseoService {

    private final DeseoRepository deseoRepository;
    private final PropiedadRepository propiedadRepository;
    private final UsuarioRepository usuarioRepository;

    public DeseoService(DeseoRepository deseoRepository, PropiedadRepository propiedadRepository,
                        UsuarioRepository usuarioRepository) {
        this.deseoRepository = deseoRepository;
        this.propiedadRepository = propiedadRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public synchronized void guardar(Long usuarioId, Long propiedadId) {

        Usuario inquilino = exigirInquilino(usuarioId);

        Propiedad propiedad = propiedadRepository.findById(propiedadId).orElse(null);
        if (propiedad == null) {
            throw new IllegalArgumentException("Ese alojamiento ya no existe.");
        }
        if (!estaGuardado(usuarioId, propiedadId)) { //si ya estaba no se guarda dos veces
            deseoRepository.saveAndFlush(new Deseo(inquilino, propiedad));
        }

    }

    public synchronized void quitar(Long usuarioId, Long propiedadId) {

        exigirInquilino(usuarioId);

        Deseo deseo = deseoRepository.findByInquilinoIdAndPropiedadId(usuarioId, propiedadId).orElse(null);
        if (deseo != null) {
            deseoRepository.delete(deseo);
        }

    }

    public List<Propiedad> misDeseos(Long usuarioId) {

        exigirInquilino(usuarioId);

        List<Propiedad> lista = new ArrayList<>();
        for (Deseo deseo : deseoRepository.findByInquilinoIdOrderByIdDesc(usuarioId)) {
            lista.add(deseo.getPropiedad());
        }
        return lista;

    }

    public boolean estaGuardado(Long usuarioId, Long propiedadId) {

        if (usuarioId == null) return false; //no ha iniciado sesion
        return deseoRepository.findByInquilinoIdAndPropiedadId(usuarioId, propiedadId).isPresent();

    }

    private Usuario exigirInquilino(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null || !"INQUILINO".equals(usuario.getRol())) {
            throw new SecurityException("Solo los inquilinos tienen lista de deseos.");
        }
        return usuario;
    }
}
