package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Propiedad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropiedadRepository extends JpaRepository<Propiedad, Long> {
}
