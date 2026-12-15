package es.uclm.rental_platform.repository;

// Añadido nuevo para #63
import es.uclm.rental_platform.domain.Pago;
import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.DocumentoIdentidad;
import es.uclm.rental_platform.domain.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

//Añadido nuevo para #59
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservas_repo_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class ReservaRepositoryTests
{

  private static final LocalDate DIA_10 = LocalDate.of(2030, 5, 10);
  private static final LocalDate DIA_15 = LocalDate.of(2030, 5, 15);

  @Autowired private ReservaRepository reservaRepository;
  @Autowired private PropiedadRepository propiedadRepository;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private EntityManager entityManager;

  private Usuario inquilino;
  private Usuario propietario;
  private Propiedad casa;

  @BeforeEach
  void preparar()
  {
    inquilino = usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García",
        new DocumentoIdentidad("DNI", "ES", "12345678Z"), "INQUILINO", "contrasenaCifrada"));
    propietario = usuarioRepository.saveAndFlush(new Usuario("eva@example.com", "Eva", "Díaz",
        new DocumentoIdentidad("DNI", "ES", "87654321X"), "PROPIETARIO", "contrasenaCifrada"));
    casa = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
        "Junto al puente", new BigDecimal("50.00"), "VIVIENDA", "CONFIRMACION"));
  }

  private Reserva guardar(String estado)
  {
    return reservaRepository.saveAndFlush(
        new Reserva(inquilino, casa, DIA_10, DIA_15, new BigDecimal("250.00"), estado,
            // Añadido nuevo para #63
            new Pago("PAYPAL")));
  }

  private boolean ocupada(LocalDate entrada, LocalDate salida)
  {
    return reservaRepository.existsByPropiedadIdAndEstadoNotAndFechaEntradaBeforeAndFechaSalidaAfter(
        casa.getId(), "RECHAZADA", salida, entrada);
  }

  @Test
  void testGuardarYRecuperarReserva()
  {
    Reserva guardada = guardar("PENDIENTE");
    Long id = guardada.getId();
    String referencia = guardada.getPago().getReferencia();

    entityManager.clear();
    Reserva recuperada = reservaRepository.findById(id).orElseThrow();

    assertEquals("ana@example.com", recuperada.getInquilino().getEmail(), "Correo del inquilino asociado");
    assertEquals("Casa del río", recuperada.getPropiedad().getTitulo(), "Título de la propiedad reservada");
    assertEquals(DIA_10, recuperada.getFechaEntrada(), "Día de entrada guardado");
    assertEquals(DIA_15, recuperada.getFechaSalida(), "Día de salida guardado");
    assertEquals(new BigDecimal("250.00"), recuperada.getTotal(), "Importe total recuperado");
    assertEquals("PENDIENTE", recuperada.getEstado(), "Estado inicial de la solicitud");
    // Añadido nuevo para #63
    assertEquals("PAYPAL", recuperada.getPago().getMetodo(), "Método de pago elegido");
    assertEquals(referencia, recuperada.getPago().getReferencia(), "Referencia del pago al recuperar la reserva");
    assertFalse(recuperada.getPago().isDevuelto(), "El pago nuevo aún no se ha devuelto");
  }

  @Test
  void testEstaOcupadaSiCoincideAlgunDia()
  {
    guardar("CONFIRMADA");

    // las mismas fechas
    assertTrue(ocupada(DIA_10, DIA_15), "El intervalo exacto debe estar ocupado");
    // solo la primera noche
    assertTrue(ocupada(DIA_10.minusDays(2), DIA_10.plusDays(1)), "La primera noche compartida impide reservar");
    // solo la ultima noche
    assertTrue(ocupada(DIA_15.minusDays(1), DIA_15.plusDays(3)), "La última noche compartida impide reservar");
    // por dentro
    assertTrue(ocupada(DIA_10.plusDays(1), DIA_15.minusDays(1)), "Un intervalo interior también está ocupado");
    // por fuera
    assertTrue(ocupada(DIA_10.minusDays(1), DIA_15.plusDays(1)), "Un intervalo que engloba la reserva se solapa");
  }

  @Test
  void testSePuedeEntrarElDiaQueSaleOtro()
  {
    guardar("CONFIRMADA");

    assertFalse(ocupada(DIA_15, DIA_15.plusDays(2)), "Se puede entrar el día de salida");
    assertFalse(ocupada(DIA_10.minusDays(2), DIA_10), "Se puede salir el día de entrada");
  }

  @Test
  void testLasPendientesOcupanYLasRechazadasNo()
  {
    Reserva reserva = guardar("PENDIENTE");
    assertTrue(ocupada(DIA_10, DIA_15), "La reserva activa bloquea sus fechas");

    reserva.setEstado("RECHAZADA");
    reservaRepository.saveAndFlush(reserva);
    assertFalse(ocupada(DIA_10, DIA_15), "El rechazo libera las fechas");
  }

  @Test
  void testBuscarPorInquilinoYPendientesDelPropietario()
  {
    Reserva pendiente = guardar("PENDIENTE");
    Reserva confirmada = reservaRepository.saveAndFlush(new Reserva(inquilino, casa,
        DIA_15, DIA_15.plusDays(1), new BigDecimal("50.00"), "CONFIRMADA",
            // Añadido nuevo para #63
            new Pago("PAYPAL")));

    List<Reserva> mias = reservaRepository.findByInquilinoIdOrderByFechaEntradaDesc(inquilino.getId());
    List<Reserva> pendientes = reservaRepository
        .findByPropiedadPropietarioIdAndEstadoOrderByFechaEntradaAsc(propietario.getId(), "PENDIENTE");

    assertEquals(2, mias.size(), "Solo se recuperan las reservas del inquilino");
    // primero la mas nueva
    assertEquals(confirmada.getId(), mias.get(0).getId(), "La reserva más reciente debe aparecer primero");
    assertEquals(1, pendientes.size(), "Solo queda una solicitud pendiente");
    assertEquals(pendiente.getId(), pendientes.get(0).getId(), "La solicitud debe pertenecer al propietario");
    assertTrue(reservaRepository.findByInquilinoIdOrderByFechaEntradaDesc(propietario.getId()).isEmpty(),
        "El propietario no figura como inquilino");
  }

}
