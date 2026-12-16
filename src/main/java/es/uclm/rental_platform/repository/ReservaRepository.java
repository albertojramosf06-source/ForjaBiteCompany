
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

//Añadido nuevo para #59
public interface ReservaRepository extends JpaRepository<Reserva, Long>
{

  List<Reserva> findByInquilinoIdOrderByFechaEntradaDesc(Long inquilinoId);

  List<Reserva> findByPropiedadPropietarioIdAndEstadoOrderByFechaEntradaAsc(Long propietarioId, String estado);

  //Hay otra reserva en esas fechas si entra antes de que salgas tu y sale despues de que entres.
  //El estado es el que NO cuenta (las rechazadas). OJO con el orden: primero la salida y luego la entrada
  boolean existsByPropiedadIdAndEstadoNotAndFechaEntradaBeforeAndFechaSalidaAfter(
      Long propiedadId, String estado, LocalDate salida, LocalDate entrada);
}
