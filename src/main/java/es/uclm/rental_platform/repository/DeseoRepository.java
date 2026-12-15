
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Deseo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

//Añadido nuevo para #64
public interface DeseoRepository extends JpaRepository<Deseo, Long> {

  List<Deseo> findByInquilinoIdOrderByIdDesc(Long inquilinoId);

  Optional<Deseo> findByInquilinoIdAndPropiedadId(Long inquilinoId, Long propiedadId);
}
