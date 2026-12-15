package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Añadido nuevo para #60
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservas_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class ReservaServiceTests {
    private static final String PAYPAL = "PAYPAL";

    private static final String CONTRASENA = "secreta123";

    @Autowired private ReservaService reservaService;
    @Autowired private UsuarioService usuarioService;
    @Autowired private ReservaRepository reservaRepository;
    @Autowired private PropiedadRepository propiedadRepository;

    private Usuario inquilino;
    private Usuario propietario;
    private Propiedad inmediata;
    private Propiedad conSolicitud;

    @BeforeEach
    void preparar() {
        inquilino = usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z", CONTRASENA);
        propietario = usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X", CONTRASENA);
        inmediata = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
                "Junto al puente", new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
        conSolicitud = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Habitación norte", "Talavera",
                "Con vistas", new BigDecimal("30.00"), "HABITACION", "CONFIRMACION"));
    }

    //Fecha dentro de x dias, para que las pruebas no caduquen
    private String dentroDe(int dias) {
        return LocalDate.now().plusDays(dias).toString();
    }

    private void comprobarError(String mensaje, Propiedad propiedad, String entrada, String salida) {
        Long usuarioId = inquilino.getId();
        Long propiedadId = propiedad.getId();
        long antes = reservaRepository.count();

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                reservaService.reservar(usuarioId, propiedadId, entrada, salida, PAYPAL));

        assertEquals(mensaje, error.getMessage());
        assertEquals(antes, reservaRepository.count());
    }

    @Test
    void reservaInmediataQuedaConfirmadaConSuTotal() {
        Reserva reserva = reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

        assertNotNull(reserva.getId());
        assertEquals("CONFIRMADA", reserva.getEstado());
        assertEquals(new BigDecimal("226.50"), reserva.getTotal()); //3 noches x 75,50
        assertEquals(inquilino.getId(), reserva.getInquilino().getId());
        assertEquals(LocalDate.now().plusDays(10), reserva.getFechaEntrada());
    }

    @Test
    void conConfirmacionQuedaPendiente() {
        Reserva reserva = reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(11), PAYPAL);

        assertEquals("PENDIENTE", reserva.getEstado());
        assertEquals(new BigDecimal("30.00"), reserva.getTotal());
    }

    @Test
    void sePuedeEntrarHoyPeroNoAyer() {
        comprobarError("La fecha de entrada no puede ser un día pasado.", inmediata, dentroDe(-1), dentroDe(2));

        reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(0), dentroDe(1), PAYPAL);
        assertEquals(1, reservaRepository.count());
    }

    @Test
    void laSalidaTieneQueSerDespuesDeLaEntrada() {
        String mensaje = "La fecha de salida debe ser posterior a la de entrada.";

        comprobarError(mensaje, inmediata, dentroDe(5), dentroDe(5));
        comprobarError(mensaje, inmediata, dentroDe(5), dentroDe(4));
    }

    @Test
    void rechazarFechasVaciasOMalEscritas() {
        String[] fechasMalas = {null, "", "hola", "2030-02-31", "10/05/2030"};

        for (String fechaMala : fechasMalas) {
            comprobarError("Elige la fecha de entrada y la de salida.", inmediata, fechaMala, dentroDe(5));
            comprobarError("Elige la fecha de entrada y la de salida.", inmediata, dentroDe(5), fechaMala);
        }
    }

    @Test
    void noSePuedeReservarSiEstaOcupado() {
        reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

        comprobarError("El alojamiento está ocupado en esas fechas. Prueba con otras.",
                inmediata, dentroDe(12), dentroDe(15));
    }

    @Test
    void sePuedeReservarJustoDespuesDeOtraOEnOtroAlojamiento() {
        reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

        reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(13), dentroDe(14), PAYPAL);
        reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(13), PAYPAL);

        assertEquals(3, reservaRepository.count());
    }

    @Test
    void soloReservanLosInquilinos() {
        Long propietarioId = propietario.getId();
        Long propiedadId = inmediata.getId();
        String entrada = dentroDe(10);
        String salida = dentroDe(11);

        SecurityException error = assertThrows(SecurityException.class, () ->
                reservaService.reservar(propietarioId, propiedadId, entrada, salida, PAYPAL));

        assertEquals("Solo los inquilinos pueden reservar.", error.getMessage());
        assertEquals(0, reservaRepository.count());
    }

    @Test
    void noSePuedeReservarUnAlojamientoQueNoExiste() {
        Long usuarioId = inquilino.getId();
        String entrada = dentroDe(10);
        String salida = dentroDe(11);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                reservaService.reservar(usuarioId, 99999L, entrada, salida, PAYPAL));

        assertEquals("Ese alojamiento ya no existe.", error.getMessage());
    }

    //Añadido nuevo para #61
    private Reserva crearSolicitud() {
        return reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(13), PAYPAL);
    }

    @Test
    void elPropietarioVeSusPendientesYLasConfirma() {
        reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL); //esta no sale, ya esta confirmada
        Reserva solicitud = crearSolicitud();

        assertEquals(1, reservaService.solicitudesPendientes(propietario.getId()).size());
        assertEquals(solicitud.getId(), reservaService.solicitudesPendientes(propietario.getId()).get(0).getId());

        reservaService.confirmar(propietario.getId(), solicitud.getId());

        assertEquals("CONFIRMADA", reservaRepository.findById(solicitud.getId()).orElseThrow().getEstado());
        assertEquals(0, reservaService.solicitudesPendientes(propietario.getId()).size());
    }

    @Test
    void alRechazarSeLiberanLasFechas() {
        Reserva solicitud = crearSolicitud();

        reservaService.rechazar(propietario.getId(), solicitud.getId());

        assertEquals("RECHAZADA", reservaRepository.findById(solicitud.getId()).orElseThrow().getEstado());
        crearSolicitud(); //las mismas fechas otra vez
        assertEquals(2, reservaRepository.count());
    }

    @Test
    void unaSolicitudContestadaNoSePuedeCambiar() {
        Long propietarioId = propietario.getId();
        Long solicitudId = crearSolicitud().getId();
        reservaService.confirmar(propietarioId, solicitudId);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                reservaService.rechazar(propietarioId, solicitudId));

        assertEquals("Esa solicitud ya estaba contestada.", error.getMessage());
        assertEquals("CONFIRMADA", reservaRepository.findById(solicitudId).orElseThrow().getEstado());
    }

    @Test
    void otroPropietarioNiElInquilinoPuedenContestar() {
        Long solicitudId = crearSolicitud().getId();
        Long inquilinoId = inquilino.getId();
        Long otroId = usuarioService.registrarPropietario("luis@example.com", "Luis", "Gil", "DNI", "ES", "00000000T", CONTRASENA).getId();

        SecurityException error = assertThrows(SecurityException.class, () ->
                reservaService.confirmar(otroId, solicitudId));
        assertEquals("Esa solicitud no es de tus alojamientos.", error.getMessage());
        assertThrows(SecurityException.class, () -> reservaService.rechazar(inquilinoId, solicitudId));

        assertEquals(0, reservaService.solicitudesPendientes(otroId).size());
        assertEquals("PENDIENTE", reservaRepository.findById(solicitudId).orElseThrow().getEstado());
    }

    @Test
    void noSePuedeContestarUnaSolicitudQueNoExiste() {
        Long propietarioId = propietario.getId();

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                reservaService.confirmar(propietarioId, 99999L));

        assertEquals("Esa solicitud no existe.", error.getMessage());
    }

    //Añadido nuevo para #62
    @Test
    void cadaInquilinoVeSoloSusReservas() {
        Usuario otro = usuarioService.registrarUsuario(
                "luis@example.com", "Luis", "Gil",
                "DNI", "ES", "00000000T", CONTRASENA);

        Reserva primera = reservaService.reservar(
                inquilino.getId(), conSolicitud.getId(),
                dentroDe(10), dentroDe(12), PAYPAL);

        Reserva segunda = reservaService.reservar(
                inquilino.getId(), inmediata.getId(),
                dentroDe(20), dentroDe(21), PAYPAL);

        Long propietarioId = propietario.getId();

        assertEquals(2, reservaService.misReservas(inquilino.getId()).size());
        assertEquals(segunda.getId(), reservaService.misReservas(inquilino.getId()).get(0).getId());
        assertEquals(primera.getId(), reservaService.misReservas(inquilino.getId()).get(1).getId());
        assertEquals(0, reservaService.misReservas(otro.getId()).size());
        assertThrows(SecurityException.class, () -> reservaService.misReservas(propietarioId));
    }

    @Test
    void laReservaGuardaElPagoConSuReferencia() {
        String[] metodos = {"TARJETA_CREDITO", "TARJETA_DEBITO", "PAYPAL"};
        int dia = 10;

        for (String metodo : metodos) {
            Reserva reserva = reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(dia), dentroDe(dia + 1), metodo);

            assertEquals(metodo, reserva.getPago().getMetodo());
            assertEquals(36, reserva.getPago().getReferencia().length());
            assertFalse(reserva.getPago().isDevuelto());
            dia++;
        }
        assertEquals(3, reservaRepository.count());
    }

    @Test
    void sinMetodoDePagoValidoNoSeReserva() {
        Long usuarioId = inquilino.getId();
        Long propiedadId = inmediata.getId();
        String entrada = dentroDe(10);
        String salida = dentroDe(11);
        String[] metodosMalos = {null, "", "EFECTIVO"};

        for (String metodoMalo : metodosMalos) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                    reservaService.reservar(usuarioId, propiedadId, entrada, salida, metodoMalo));
            assertEquals("Elige cómo quieres pagar.", error.getMessage());
        }
        assertEquals(0, reservaRepository.count());
    }

    @Test
    void seDevuelveElDineroSoloSiSeRechaza() {
        Long confirmada = reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(20), dentroDe(21), PAYPAL).getId();
        Long rechazada = crearSolicitud().getId();

        reservaService.confirmar(propietario.getId(), confirmada);
        reservaService.rechazar(propietario.getId(), rechazada);

        assertFalse(reservaRepository.findById(confirmada).orElseThrow().getPago().isDevuelto());
        assertTrue(reservaRepository.findById(rechazada).orElseThrow().getPago().isDevuelto());
    }

}
