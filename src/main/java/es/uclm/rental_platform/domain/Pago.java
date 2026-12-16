
// ForjaByte Company - Plataforma de alquiler de viviendas
package es.uclm.rental_platform.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

//Añadido nuevo para #63. El pago es simulado, no se guarda ningun dato de la tarjeta
@Entity
@Table(name = "pagos")
public class Pago
{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  //TARJETA_CREDITO, TARJETA_DEBITO o PAYPAL
  @Column(nullable = false, length = 20)
  private String metodo;

  @Column(nullable = false, unique = true, length = 36)
  private String referencia;

  @Column(nullable = false)
  private boolean devuelto;

  protected Pago()
  {
    // JPA necesita un constructor sin argumentos para recuperar las entidades.
  }

  public Pago(String metodo)
  {

    this.metodo = metodo;
    // una distinta para cada pago
    this.referencia = UUID.randomUUID().toString();
    this.devuelto = false;

  }

  public Long getId()
  {
    return id;
  }

  public String getMetodo()
  {
    return metodo;
  }

  public String getReferencia()
  {
    return referencia;
  }

  public boolean isDevuelto()
  {
    return devuelto;
  }

  public void setDevuelto(boolean devuelto)
  {
    this.devuelto = devuelto;
  }
}
