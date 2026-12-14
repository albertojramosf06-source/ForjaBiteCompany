package es.uclm.rental_platform.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "propiedades")
public class Propiedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "propietario_id", nullable = false)
    private Usuario propietario;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String ubicacion;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private String modalidad;

    protected Propiedad() {}

    public Propiedad(Usuario propietario, String titulo, String ubicacion, String descripcion,
                     BigDecimal precio, String tipo, String modalidad) {
        this.propietario = propietario;
        this.titulo = titulo;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
        this.precio = precio;
        this.tipo = tipo;
        this.modalidad = modalidad;
    }

    public Long getId() { return id; }
    public Usuario getPropietario() { return propietario; }
    public String getTitulo() { return titulo; }
    public String getUbicacion() { return ubicacion; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public String getTipo() { return tipo; }
    public String getModalidad() { return modalidad; }
}
