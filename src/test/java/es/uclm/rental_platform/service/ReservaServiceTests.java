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
class ReservaServiceTests
{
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
  void preparar()
  {
    inquilino = usuarioService.registrarUsuario("ana@example.com", "Ana", "García", "DNI", "ES", "12345678Z",
        CONTRASENA);
    propietario = usuarioService.registrarPropietario("eva@example.com", "Eva", "Díaz", "DNI", "ES", "87654321X",
        CONTRASENA);
    inmediata = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
        "Junto al puente", new BigDecimal("75.50"), "VIVIENDA", "INMEDIATA"));
    conSolicitud = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Habitación norte", "Talavera",
        "Con vistas", new BigDecimal("30.00"), "HABITACION", "CONFIRMACION"));
  }

  //Fecha dentro de x dias, para que las pruebas no caduquen
  private String dentroDe(int dias)
  {
    return LocalDate.now().plusDays(dias).toString();
  }

  private void comprobarError(String mensaje, Propiedad propiedad, String entrada, String salida)
  {
    Long usuarioId = inquilino.getId();
    Long propiedadId = propiedad.getId();
    long antes = reservaRepository.count();

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
        reservaService.reservar(usuarioId, propiedadId, entrada, salida, PAYPAL),
        "La reserva inválida debe rechazarse");

    assertEquals(mensaje, error.getMessage(), "El mensaje debe indicar el motivo de rechazo");
    assertEquals(antes, reservaRepository.count(), "El rechazo no debe crear reservas");
  }

  @Test
  void testReservaInmediataQuedaConfirmadaConSuTotal()
  {
    Reserva reserva = reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

    assertNotNull(reserva.getId(), "La reserva debe quedar guardada");
    assertEquals("CONFIRMADA", reserva.getEstado(), "La reserva inmediata debe confirmarse");
    assertEquals(new BigDecimal("226.50"), reserva.getTotal(),
        // 3 noches x 75,50
        "El total debe incluir todas las noches y los céntimos");
    assertEquals(inquilino.getId(), reserva.getInquilino().getId(),
        "La reserva pertenece al inquilino que la solicita");
    assertEquals(LocalDate.now().plusDays(10), reserva.getFechaEntrada(),
        "La entrada debe coincidir con la solicitada");
  }

  @Test
  void testConConfirmacionQuedaPendiente()
  {
    Reserva reserva = reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(11),
        PAYPAL);

    assertEquals("PENDIENTE", reserva.getEstado(), "La solicitud necesita aprobación");
    assertEquals(new BigDecimal("30.00"), reserva.getTotal(), "Precio de la estancia solicitada");
  }

  @Test
  void testSePuedeEntrarHoyPeroNoAyer()
  {
    comprobarError("La fecha de entrada no puede ser un día pasado.", inmediata, dentroDe(-1), dentroDe(2));

    reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(0), dentroDe(1), PAYPAL);
    assertEquals(1, reservaRepository.count(), "La solicitud se guarda una sola vez");
  }

  @Test
  void testLaSalidaTieneQueSerDespuesDeLaEntrada()
  {
    String mensaje = "La fecha de salida debe ser posterior a la de entrada.";

    comprobarError(mensaje, inmediata, dentroDe(5), dentroDe(5));
    comprobarError(mensaje, inmediata, dentroDe(5), dentroDe(4));
  }

  @Test
  void testRechazarFechasVaciasOMalEscritas()
  {
    String[] fechasMalas = {null, "", "hola", "2030-02-31", "10/05/2030"};

    for (String fechaMala : fechasMalas)
    {
      comprobarError("Elige la fecha de entrada y la de salida.", inmediata, fechaMala, dentroDe(5));
      comprobarError("Elige la fecha de entrada y la de salida.", inmediata, dentroDe(5), fechaMala);
    }
  }

  @Test
  void testNoSePuedeReservarSiEstaOcupado()
  {
    reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

    comprobarError("El alojamiento está ocupado en esas fechas. Prueba con otras.",
        inmediata, dentroDe(12), dentroDe(15));
  }

  @Test
  void testSePuedeReservarJustoDespuesDeOtraOEnOtroAlojamiento()
  {
    reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13), PAYPAL);

    reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(13), dentroDe(14), PAYPAL);
    reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(13), PAYPAL);

    assertEquals(3, reservaRepository.count(), "Las estancias compatibles deben conservarse");
  }

  @Test
  void testSoloReservanLosInquilinos()
  {
    Long propietarioId = propietario.getId();
    Long propiedadId = inmediata.getId();
    String entrada = dentroDe(10);
    String salida = dentroDe(11);

    SecurityException error = assertThrows(SecurityException.class, () ->
        reservaService.reservar(propietarioId, propiedadId, entrada, salida, PAYPAL),
        "Un propietario no puede reservar");

    assertEquals("Solo los inquilinos pueden reservar.", error.getMessage(),
        "El aviso debe explicar la restricción de rol");
    assertEquals(0, reservaRepository.count(), "No se debe guardar una reserva sin permiso");
  }

  @Test
  void testNoSePuedeReservarUnAlojamientoQueNoExiste()
  {
    Long usuarioId = inquilino.getId();
    String entrada = dentroDe(10);
    String salida = dentroDe(11);

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
        reservaService.reservar(usuarioId, 99999L, entrada, salida, PAYPAL),
        "Debe rechazarse un alojamiento inexistente");

    assertEquals("Ese alojamiento ya no existe.", error.getMessage(),
        "El aviso debe identificar el alojamiento ausente");
  }

  //Añadido nuevo para #61
  private Reserva crearSolicitud()
  {
    return reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(10), dentroDe(13), PAYPAL);
  }

  @Test
  void testElPropietarioVeSusPendientesYLasConfirma()
  {
    reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(10), dentroDe(13),
        // esta no sale, ya esta confirmada
        PAYPAL);
    Reserva solicitud = crearSolicitud();

    assertEquals(1, reservaService.solicitudesPendientes(propietario.getId()).size(),
        "Debe quedar una solicitud por resolver");
    assertEquals(solicitud.getId(), reservaService.solicitudesPendientes(propietario.getId()).get(0).getId(),
        "Solo se debe mostrar la solicitud propia");

    reservaService.confirmar(propietario.getId(), solicitud.getId());

    assertEquals("CONFIRMADA", reservaRepository.findById(solicitud.getId()).orElseThrow().getEstado(),
        "La confirmación debe persistir");
    assertEquals(0, reservaService.solicitudesPendientes(propietario.getId()).size(),
        "La solicitud confirmada sale de pendientes");
  }

  @Test
  void testAlRechazarSeLiberanLasFechas()
  {
    Reserva solicitud = crearSolicitud();

    reservaService.rechazar(propietario.getId(), solicitud.getId());

    assertEquals("RECHAZADA", reservaRepository.findById(solicitud.getId()).orElseThrow().getEstado(),
        "El rechazo debe persistir");
    // las mismas fechas otra vez
    crearSolicitud();
    assertEquals(2, reservaRepository.count(), "Se puede volver a reservar tras el rechazo");
  }

  @Test
  void testUnaSolicitudContestadaNoSePuedeCambiar()
  {
    Long propietarioId = propietario.getId();
    Long solicitudId = crearSolicitud().getId();
    reservaService.confirmar(propietarioId, solicitudId);

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
        reservaService.rechazar(propietarioId, solicitudId),
        "Una solicitud resuelta no se puede contestar dos veces");

    assertEquals("Esa solicitud ya estaba contestada.", error.getMessage(),
        "El aviso debe indicar que ya se respondió");
    assertEquals("CONFIRMADA", reservaRepository.findById(solicitudId).orElseThrow().getEstado(),
        "La segunda respuesta no cambia el estado");
  }

  @Test
  void testOtroPropietarioNiElInquilinoPuedenContestar()
  {
    Long solicitudId = crearSolicitud().getId();
    Long inquilinoId = inquilino.getId();
    Long otroId = usuarioService.registrarPropietario("luis@example.com", "Luis", "Gil", "DNI", "ES", "00000000T",
        CONTRASENA).getId();

    SecurityException error = assertThrows(SecurityException.class, () ->
        reservaService.confirmar(otroId, solicitudId), "Otro propietario no puede confirmar la solicitud");
    assertEquals("Esa solicitud no es de tus alojamientos.", error.getMessage(),
        "El aviso debe explicar la falta de titularidad");
    assertThrows(SecurityException.class, () -> reservaService.rechazar(inquilinoId, solicitudId),
        "El inquilino no puede rechazar la solicitud");

    assertEquals(0, reservaService.solicitudesPendientes(otroId).size(), "No se deben listar solicitudes ajenas");
    assertEquals("PENDIENTE", reservaRepository.findById(solicitudId).orElseThrow().getEstado(),
        "Un intento ajeno mantiene la solicitud pendiente");
  }

  @Test
  void testNoSePuedeContestarUnaSolicitudQueNoExiste()
  {
    Long propietarioId = propietario.getId();

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
        reservaService.confirmar(propietarioId, 99999L), "Se rechaza una solicitud inexistente");

    assertEquals("Esa solicitud no existe.", error.getMessage(), "El aviso debe indicar que falta la solicitud");
  }

  //Añadido nuevo para #62
  @Test
  void testCadaInquilinoVeSoloSusReservas()
  {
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

    assertEquals(2, reservaService.misReservas(inquilino.getId()).size(), "Se recuperan las dos reservas propias");
    assertEquals(segunda.getId(), reservaService.misReservas(inquilino.getId()).get(0).getId(),
        "La reserva más reciente va primero");
    assertEquals(primera.getId(), reservaService.misReservas(inquilino.getId()).get(1).getId(),
        "La reserva anterior va después");
    assertEquals(0, reservaService.misReservas(otro.getId()).size(), "Otro inquilino no ve estas reservas");
    assertThrows(SecurityException.class, () -> reservaService.misReservas(propietarioId),
        "El acceso al historial exige ser inquilino");
  }

  @Test
  void testLaReservaGuardaElPagoConSuReferencia()
  {
    String[] metodos = {"TARJETA_CREDITO", "TARJETA_DEBITO", "PAYPAL"};
    int dia = 10;

    for (String metodo : metodos)
    {
      Reserva reserva = reservaService.reservar(inquilino.getId(), inmediata.getId(), dentroDe(dia),
          dentroDe(dia + 1), metodo);

      assertEquals(metodo, reserva.getPago().getMetodo(), "El pago debe mantener el método seleccionado");
      assertEquals(36, reserva.getPago().getReferencia().length(),
          "La referencia debe tener la longitud de un UUID");
      assertFalse(reserva.getPago().isDevuelto(), "El pago inicial no figura como devuelto");
      dia++;
    }
    assertEquals(3, reservaRepository.count(), "Se guarda una reserva por cada método válido");
  }

  @Test
  void testSinMetodoDePagoValidoNoSeReserva()
  {
    Long usuarioId = inquilino.getId();
    Long propiedadId = inmediata.getId();
    String entrada = dentroDe(10);
    String salida = dentroDe(11);
    String[] metodosMalos = {null, "", "EFECTIVO"};

    for (String metodoMalo : metodosMalos)
    {
      IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
          reservaService.reservar(usuarioId, propiedadId, entrada, salida, metodoMalo),
          "Debe rechazarse un método desconocido");
      assertEquals("Elige cómo quieres pagar.", error.getMessage(), "El aviso debe indicar cómo elegir el pago");
    }
    assertEquals(0, reservaRepository.count(), "Un pago inválido no genera una reserva");
  }

  @Test
  void testSeDevuelveElDineroSoloSiSeRechaza()
  {
    Long confirmada = reservaService.reservar(inquilino.getId(), conSolicitud.getId(), dentroDe(20), dentroDe(21),
        PAYPAL).getId();
    Long rechazada = crearSolicitud().getId();

    reservaService.confirmar(propietario.getId(), confirmada);
    reservaService.rechazar(propietario.getId(), rechazada);

    assertFalse(reservaRepository.findById(confirmada).orElseThrow().getPago().isDevuelto(),
        "Confirmar mantiene el cobro");
    assertTrue(reservaRepository.findById(rechazada).orElseThrow().getPago().isDevuelto(),
        "Rechazar marca el pago como devuelto");
  }

}
