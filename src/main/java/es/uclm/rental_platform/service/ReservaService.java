package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Pago; //Añadido nuevo para #63
import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.ReservaRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

//Añadido nuevo para #60
@Service
public class ReservaService {
    private static final int LONGITUD_FECHA_ISO = 10;

    private static final String PENDIENTE = "PENDIENTE"; //Añadido nuevo para #61

    private final ReservaRepository reservaRepository;
    private final PropiedadRepository propiedadRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(ReservaRepository reservaRepository, PropiedadRepository propiedadRepository,
                          UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.propiedadRepository = propiedadRepository;
        this.usuarioRepository = usuarioRepository;
    }

    //synchronized para que dos personas no reserven lo mismo a la vez
    public synchronized Reserva reservar(Long usuarioId, Long propiedadId, String entrada, String salida,
                                         String metodoPago) { //Añadido nuevo para #63

        Usuario inquilino = exigirInquilino(usuarioId);

        Propiedad propiedad = propiedadRepository.findById(propiedadId).orElse(null);
        if (propiedad == null) {
            throw new IllegalArgumentException("Ese alojamiento ya no existe.");
        }

        LocalDate fechaEntrada = leerFecha(entrada);
        LocalDate fechaSalida = leerFecha(salida);
        comprobarFechas(fechaEntrada, fechaSalida);

        if (!estaLibre(propiedadId, fechaEntrada, fechaSalida)) {
            throw new IllegalArgumentException("El alojamiento está ocupado en esas fechas. Prueba con otras.");
        }

        //Añadido nuevo para #63
        if (!"TARJETA_CREDITO".equals(metodoPago) && !"TARJETA_DEBITO".equals(metodoPago) && !"PAYPAL".equals(metodoPago)) {
            throw new IllegalArgumentException("Elige cómo quieres pagar.");
        }

        long noches = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
        BigDecimal total = propiedad.getPrecio().multiply(BigDecimal.valueOf(noches));

        String estado = PENDIENTE;
        if ("INMEDIATA".equals(propiedad.getModalidad())) {
            estado = "CONFIRMADA"; //si es inmediata no hace falta esperar al propietario
        }

        return reservaRepository.saveAndFlush(
                new Reserva(inquilino, propiedad, fechaEntrada, fechaSalida, total, estado,
                        new Pago(metodoPago))); //Añadido nuevo para #63

    }

    //Añadido nuevo para #61
    public List<Reserva> solicitudesPendientes(Long usuarioId) {
        Usuario propietario = exigirPropietario(usuarioId);
        return reservaRepository.findByPropiedadPropietarioIdAndEstadoOrderByFechaEntradaAsc(
                propietario.getId(), PENDIENTE);
    }

    //Añadido nuevo para #61
    public synchronized void confirmar(Long usuarioId, Long reservaId) {

        Reserva reserva = buscarSolicitud(usuarioId, reservaId);
        reserva.setEstado("CONFIRMADA");
        reservaRepository.saveAndFlush(reserva);

    }

    //Añadido nuevo para #61
    public synchronized void rechazar(Long usuarioId, Long reservaId) {

        Reserva reserva = buscarSolicitud(usuarioId, reservaId);
        reserva.setEstado("RECHAZADA");
        reserva.getPago().setDevuelto(true); //Añadido nuevo para #63, se le devuelve el dinero
        reservaRepository.saveAndFlush(reserva);

    }

    //Añadido nuevo para #61: comprueba que la solicitud existe, que es suya y que sigue pendiente
    private Reserva buscarSolicitud(Long usuarioId, Long reservaId) {

        Usuario propietario = exigirPropietario(usuarioId);

        Reserva reserva = reservaRepository.findById(reservaId).orElse(null);
        if (reserva == null) {
            throw new IllegalArgumentException("Esa solicitud no existe.");
        }
        if (!reserva.getPropiedad().getPropietario().getId().equals(propietario.getId())) {
            throw new SecurityException("Esa solicitud no es de tus alojamientos.");
        }
        if (!PENDIENTE.equals(reserva.getEstado())) {
            throw new IllegalArgumentException("Esa solicitud ya estaba contestada.");
        }
        return reserva;

    }

        //Añadido nuevo para #62
    public List<Reserva> misReservas(Long usuarioId) {
        Usuario inquilino = exigirInquilino(usuarioId);
        return reservaRepository.findByInquilinoIdOrderByFechaEntradaDesc(inquilino.getId());
    }

    public boolean estaLibre(Long propiedadId, LocalDate entrada, LocalDate salida) {
        boolean ocupada = reservaRepository.existsByPropiedadIdAndEstadoNotAndFechaEntradaBeforeAndFechaSalidaAfter(
                propiedadId, "RECHAZADA", salida, entrada);
        return (!ocupada);
    }

    public LocalDate leerFecha(String fecha) {

        //Las fechas llegan asi: 2026-12-20, o sea 10 caracteres
        if (fecha == null || fecha.length() != LONGITUD_FECHA_ISO) {
            throw new IllegalArgumentException("Elige la fecha de entrada y la de salida.");
        }
        try {
            return LocalDate.parse(fecha);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Elige la fecha de entrada y la de salida.");
        }

    }

    public void comprobarFechas(LocalDate entrada, LocalDate salida) {

        if (entrada.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de entrada no puede ser un día pasado.");
        }
        if (!salida.isAfter(entrada)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la de entrada.");
        }

    }

    //Se mira el rol en la base de datos, no el de la sesion
    private Usuario exigirInquilino(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null || !"INQUILINO".equals(usuario.getRol())) {
            throw new SecurityException("Solo los inquilinos pueden reservar.");
        }
        return usuario;
    }

    //Añadido nuevo para #61
    private Usuario exigirPropietario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null || !"PROPIETARIO".equals(usuario.getRol())) {
            throw new SecurityException("Solo los propietarios pueden ver las solicitudes.");
        }
        return usuario;
    }
}