
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Propiedad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropiedadRepository extends JpaRepository<Propiedad, Long> {

  // Búsqueda de #4: el destino puede ser parte de la ubicación y no distingue mayúsculas.
  List<Propiedad> findByUbicacionContainingIgnoreCaseOrderByIdDesc(String destino);

  List<Propiedad> findByUbicacionContainingIgnoreCaseAndTipoOrderByIdDesc(String destino, String tipo);
}
