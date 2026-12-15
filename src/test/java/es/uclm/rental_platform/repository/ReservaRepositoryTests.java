package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Pago; //Añadido nuevo para #63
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
class ReservaRepositoryTests {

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
    void preparar() {
        inquilino = usuarioRepository.saveAndFlush(new Usuario("ana@example.com", "Ana", "García",
                new DocumentoIdentidad("DNI", "ES", "12345678Z"), "INQUILINO", "contrasenaCifrada"));
        propietario = usuarioRepository.saveAndFlush(new Usuario("eva@example.com", "Eva", "Díaz",
                new DocumentoIdentidad("DNI", "ES", "87654321X"), "PROPIETARIO", "contrasenaCifrada"));
        casa = propiedadRepository.saveAndFlush(new Propiedad(propietario, "Casa del río", "Toledo",
                "Junto al puente", new BigDecimal("50.00"), "VIVIENDA", "CONFIRMACION"));
    }

    private Reserva guardar(String estado) {
        return reservaRepository.saveAndFlush(
                new Reserva(inquilino, casa, DIA_10, DIA_15, new BigDecimal("250.00"), estado,
                        new Pago("PAYPAL"))); //Añadido nuevo para #63
    }

    private boolean ocupada(LocalDate entrada, LocalDate salida) {
        return reservaRepository.existsByPropiedadIdAndEstadoNotAndFechaEntradaBeforeAndFechaSalidaAfter(
                casa.getId(), "RECHAZADA", salida, entrada);
    }

    @Test
    void guardarYRecuperarReserva() {
        Reserva guardada = guardar("PENDIENTE");
        Long id = guardada.getId();
        String referencia = guardada.getPago().getReferencia();

        entityManager.clear();
        Reserva recuperada = reservaRepository.findById(id).orElseThrow();

        assertEquals("ana@example.com", recuperada.getInquilino().getEmail());
        assertEquals("Casa del río", recuperada.getPropiedad().getTitulo());
        assertEquals(DIA_10, recuperada.getFechaEntrada());
        assertEquals(DIA_15, recuperada.getFechaSalida());
        assertEquals(new BigDecimal("250.00"), recuperada.getTotal());
        assertEquals("PENDIENTE", recuperada.getEstado());
        assertEquals("PAYPAL", recuperada.getPago().getMetodo()); //Añadido nuevo para #63
        assertEquals(referencia, recuperada.getPago().getReferencia());
        assertFalse(recuperada.getPago().isDevuelto());
    }

    @Test
    void estaOcupadaSiCoincideAlgunDia() {
        guardar("CONFIRMADA");

        assertTrue(ocupada(DIA_10, DIA_15)); //las mismas fechas
        assertTrue(ocupada(DIA_10.minusDays(2), DIA_10.plusDays(1))); //solo la primera noche
        assertTrue(ocupada(DIA_15.minusDays(1), DIA_15.plusDays(3))); //solo la ultima noche
        assertTrue(ocupada(DIA_10.plusDays(1), DIA_15.minusDays(1))); //por dentro
        assertTrue(ocupada(DIA_10.minusDays(1), DIA_15.plusDays(1))); //por fuera
    }

    @Test
    void sePuedeEntrarElDiaQueSaleOtro() {
        guardar("CONFIRMADA");

        assertFalse(ocupada(DIA_15, DIA_15.plusDays(2)));
        assertFalse(ocupada(DIA_10.minusDays(2), DIA_10));
    }

    @Test
    void lasPendientesOcupanYLasRechazadasNo() {
        Reserva reserva = guardar("PENDIENTE");
        assertTrue(ocupada(DIA_10, DIA_15));

        reserva.setEstado("RECHAZADA");
        reservaRepository.saveAndFlush(reserva);
        assertFalse(ocupada(DIA_10, DIA_15));
    }

    @Test
    void buscarPorInquilinoYPendientesDelPropietario() {
        Reserva pendiente = guardar("PENDIENTE");
        Reserva confirmada = reservaRepository.saveAndFlush(new Reserva(inquilino, casa,
                DIA_15, DIA_15.plusDays(1), new BigDecimal("50.00"), "CONFIRMADA", new Pago("PAYPAL"))); //Añadido nuevo para #63

        List<Reserva> mias = reservaRepository.findByInquilinoIdOrderByFechaEntradaDesc(inquilino.getId());
        List<Reserva> pendientes = reservaRepository
                .findByPropiedadPropietarioIdAndEstadoOrderByFechaEntradaAsc(propietario.getId(), "PENDIENTE");

        assertEquals(2, mias.size());
        assertEquals(confirmada.getId(), mias.get(0).getId()); //primero la mas nueva
        assertEquals(1, pendientes.size());
        assertEquals(pendiente.getId(), pendientes.get(0).getId());
        assertTrue(reservaRepository.findByInquilinoIdOrderByFechaEntradaDesc(propietario.getId()).isEmpty());
    }

}
