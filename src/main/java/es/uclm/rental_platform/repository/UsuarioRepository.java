
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.repository;

import es.uclm.rental_platform.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

// Añadido nuevo para #12
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>
{
  boolean existsByEmailIgnoreCase(String email);

  boolean existsByTipoDocumentoAndPaisEmisorAndNumeroDocumento(
      String tipoDocumento, String paisEmisor, String numeroDocumento);

  // Añadido nuevo para #12
  Optional<Usuario> findByEmailIgnoreCase(String email);
}
