package es.uclm.rental_platform.service;

import es.uclm.rental_platform.domain.Pago;
import es.uclm.rental_platform.domain.Propiedad;
import es.uclm.rental_platform.domain.Reserva;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.PropiedadRepository;
import es.uclm.rental_platform.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Búsqueda de alojamientos (#4): criterios básicos y disponibilidad por fechas.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:busqueda_test;DB_CLOSE_ON_EXIT=FALSE")
@Transactional
class BusquedaPropiedadesTests
{

  @Autowired private PropiedadService servicio;
  @Autowired private UsuarioService usuarios;
  @Autowired private PropiedadRepository propiedades;
  @Autowired private ReservaRepository reservas;

  private Usuario inquilino;
  private Propiedad casaToledo;
  private Propiedad habitacionTalavera;
  private Propiedad casaTalavera;

  @BeforeEach
  void preparar()
  {
    Usuario propietario = usuarios.registrarPropietario("eva@example.com", "Eva", "Díaz",
        "DNI", "ES", "87654321X", "secreta123");
    inquilino = usuarios.registrarUsuario("ana@example.com", "Ana", "García",
        "DNI", "ES", "12345678Z", "secreta123");
    casaToledo = guardar(propietario, "Casa del río", "Toledo", "VIVIENDA");
    habitacionTalavera = guardar(propietario, "Habitación norte", "Talavera de la Reina", "HABITACION");
    casaTalavera = guardar(propietario, "Casa del puente", "Talavera de la Reina", "VIVIENDA");
  }

  private Propiedad guardar(Usuario propietario, String titulo, String ubicacion, String tipo)
  {
    return propiedades.saveAndFlush(new Propiedad(propietario, titulo, ubicacion, "Descripción",
        new BigDecimal("50.00"), tipo, "INMEDIATA"));
  }

  // Fechas relativas a hoy para que las pruebas no caduquen.
  private static String dia(int dias)
  {
    return LocalDate.now().plusDays(dias).toString();
  }

  private void reservar(Propiedad propiedad, int entrada, int salida, String estado)
  {
    reservas.saveAndFlush(new Reserva(inquilino, propiedad, LocalDate.now().plusDays(entrada),
        LocalDate.now().plusDays(salida), new BigDecimal("150.00"), estado,
        // #63: toda reserva lleva su pago simulado
        new Pago("PAYPAL")));
  }

  private List<String> titulos(List<Propiedad> encontradas)
  {
    return encontradas.stream().map(Propiedad::getTitulo).toList();
  }

  @Test
  void testSinCriteriosDevuelveTodosLosAlojamientos()
  {
    assertEquals(titulos(servicio.listar()), titulos(servicio.buscar("", "", "", "")),
        "Sin filtros se mantiene el orden del listado");
    assertEquals(3, servicio.buscar("", "", "", "").size(), "Se esperan todos los alojamientos disponibles");
  }

  @Test
  void testFiltrarPorParteDelDestinoSinDistinguirMayusculas()
  {
    assertEquals(List.of("Casa del puente", "Habitación norte"),
        titulos(servicio.buscar("  taLAVera ", "", "", "")), "El destino parcial debe ignorar mayúsculas");
  }

  @Test
  void testFiltrarPorTipoYCombinarloConElDestino()
  {
    assertEquals(List.of("Casa del puente", "Casa del río"), titulos(servicio.buscar("", "VIVIENDA", "", "")),
        "El filtro de vivienda excluye habitaciones");
    assertEquals(List.of("Casa del puente"), titulos(servicio.buscar("Talavera", "VIVIENDA", "", "")),
        "El resultado debe cumplir ambos filtros");
  }

  @Test
  void testSinCoincidenciasDevuelveListaVacia()
  {
    assertTrue(servicio.buscar("Cuenca", "", "", "").isEmpty(), "Un destino desconocido devuelve una lista vacía");
  }

  @Test
  void testRechazarTipoDesconocido()
  {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> servicio.buscar("", "CASTILLO", "", ""), "Se debe rechazar un tipo desconocido");
    assertEquals("Selecciona un tipo de alojamiento.", error.getMessage(),
        "El aviso debe identificar el tipo incorrecto");
  }

  @ParameterizedTest(name = "entrada {0}, salida {1}")
  @CsvSource({
      "10, , Elige la fecha de entrada y la de salida.",
      ", 12, Elige la fecha de entrada y la de salida.",
      "10, 10, La fecha de salida debe ser posterior a la de entrada.",
      "12, 10, La fecha de salida debe ser posterior a la de entrada.",
      "-1, 3, La fecha de entrada no puede ser un día pasado."
  })
  void testRechazarFechasIncompletasOIncorrectas(Integer entrada, Integer salida, String mensaje)
  {
    String desde = entrada == null ? "" : dia(entrada);
    String hasta = salida == null ? "" : dia(salida);
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> servicio.buscar("", "", desde, hasta), "Las fechas incorrectas deben impedir la búsqueda");
    assertEquals(mensaje, error.getMessage(), "El aviso debe explicar el error de fechas");
  }

  @Test
  void testAceptarEntradaHoyYUnaSolaNoche()
  {
    assertEquals(3, servicio.buscar("", "", dia(0), dia(1)).size(), "Una noche desde hoy es válida");
  }

  // Reserva ocupada del día 10 al 14 (sale el 14). Cualquier solape la excluye.
  @ParameterizedTest(name = "búsqueda del {0} al {1}")
  @CsvSource({"8, 11", "13, 16", "11, 13", "9, 15", "10, 14"})
  void testExcluirAlojamientoOcupadoEnCualquierParteDelPeriodo(int entrada, int salida)
  {
    reservar(casaToledo, 10, 14, "CONFIRMADA");
    assertEquals(List.of("Casa del puente", "Habitación norte"),
        titulos(servicio.buscar("", "", dia(entrada), dia(salida))), "Debe excluirse el alojamiento ocupado");
  }

  // Límites: salir el día que entra otro, o entrar el día que sale otro, no es un solape.
  @ParameterizedTest(name = "búsqueda del {0} al {1}")
  @CsvSource({"14, 16", "8, 10"})
  void testIncluirAlojamientoCuandoLasFechasSoloSeTocan(int entrada, int salida)
  {
    reservar(casaToledo, 10, 14, "CONFIRMADA");
    assertTrue(titulos(servicio.buscar("", "", dia(entrada), dia(salida))).contains("Casa del río"),
        "Las estancias contiguas son compatibles");
  }

  @ParameterizedTest(name = "reserva {0}")
  @CsvSource({"PENDIENTE, false", "CONFIRMADA, false", "RECHAZADA, true"})
  void testSoloLasReservasRechazadasDejanLibreElAlojamiento(String estado, boolean disponible)
  {
    reservar(habitacionTalavera, 10, 14, estado);
    assertEquals(disponible,
        titulos(servicio.buscar("Talavera", "HABITACION", dia(11), dia(12))).contains("Habitación norte"),
        "La disponibilidad depende del estado de la reserva");
  }

  @Test
  void testCombinarFechasConDestinoYTipo()
  {
    reservar(casaTalavera, 10, 14, "CONFIRMADA");
    assertTrue(servicio.buscar("Talavera", "VIVIENDA", dia(12), dia(13)).isEmpty(),
        "Un alojamiento ocupado queda fuera aunque coincida el destino");
    assertEquals(List.of("Casa del puente"), titulos(servicio.buscar("Talavera", "VIVIENDA", dia(20), dia(22))),
        "Se deben aplicar fechas, destino y tipo juntos");
  }
}
