
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

//Añadido nuevo para #64: cada fila es un alojamiento guardado por un inquilino
@Entity
@Table(name = "deseos", uniqueConstraints = @UniqueConstraint(
    name = "uk_deseo", columnNames = {"inquilino_id", "propiedad_id"}))
public class Deseo
{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "inquilino_id", nullable = false)
  private Usuario inquilino;

  @ManyToOne(optional = false)
  @JoinColumn(name = "propiedad_id", nullable = false)
  private Propiedad propiedad;

  protected Deseo()
  {
    // JPA necesita un constructor sin argumentos para recuperar las entidades.
  }

  public Deseo(Usuario inquilino, Propiedad propiedad)
  {

    this.inquilino = inquilino;
    this.propiedad = propiedad;

  }

  public Long getId()
  {
    return id;
  }

  public Usuario getInquilino()
  {
    return inquilino;
  }

  public Propiedad getPropiedad()
  {
    return propiedad;
  }
}
