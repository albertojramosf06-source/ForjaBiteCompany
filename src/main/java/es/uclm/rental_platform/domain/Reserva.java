
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.domain;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
// Añadido nuevo para #61
import java.time.temporal.ChronoUnit;

//Añadido nuevo para #59
@Entity
@Table(name = "reservas")
public class Reserva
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

  @Column(name = "fecha_entrada", nullable = false)
  private LocalDate fechaEntrada;

  @Column(name = "fecha_salida", nullable = false)
  private LocalDate fechaSalida;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal total;

  //PENDIENTE, CONFIRMADA o RECHAZADA
  @Column(nullable = false, length = 20)
  private String estado;

  @OneToOne(optional = false, cascade = CascadeType.ALL)
  @JoinColumn(name = "pago_id", nullable = false, unique = true)
  private Pago pago;

  protected Reserva()
  {
    // JPA necesita un constructor sin argumentos para recuperar las entidades.
  }

  public Reserva(Usuario inquilino, Propiedad propiedad, LocalDate fechaEntrada, LocalDate fechaSalida,
         BigDecimal total, String estado, Pago pago)
  {

    this.pago = pago;
    this.inquilino = inquilino;
    this.propiedad = propiedad;
    this.fechaEntrada = fechaEntrada;
    this.fechaSalida = fechaSalida;
    this.total = total;
    this.estado = estado;

  }

  public Pago getPago()
  {
    return pago;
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

  public LocalDate getFechaEntrada()
  {
    return fechaEntrada;
  }

  public LocalDate getFechaSalida()
  {
    return fechaSalida;
  }

  //Añadido nuevo para #61: no se guardan en la base de datos, salen de las fechas
  public long getNoches()
  {
    return ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
  }

  public long getDiasQueFaltan()
  {
    return ChronoUnit.DAYS.between(LocalDate.now(), fechaEntrada);
  }

  public BigDecimal getTotal()
  {
    return total;
  }

  public String getEstado()
  {
    return estado;
  }

  public void setEstado(String estado)
  {
    this.estado = estado;
  }
}
