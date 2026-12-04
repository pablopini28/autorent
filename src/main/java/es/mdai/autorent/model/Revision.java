package es.mdai.autorent.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Revisión de mantenimiento de un vehículo. Es una composición: solo existe
 * como parte de su vehículo y se borra con él (cascade + orphanRemoval en Vehiculo).
 */
@Entity
@Table(name = "revisiones")
public class Revision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(nullable = false)
    private double coste;

    // Integer y no int: el taller no siempre anota los kilómetros, así que puede faltar (null)
    private Integer kilometros;

    // Lado propietario: la clave ajena vehiculo_id está en la tabla revisiones
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    protected Revision() {
        // Constructor vacío que exige JPA
    }

    public Revision(LocalDate fecha, String descripcion, double coste, Integer kilometros) {
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.coste = coste;
        this.kilometros = kilometros;
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public double getCoste() { return coste; }
    public Integer getKilometros() { return kilometros; }
    public Vehiculo getVehiculo() { return vehiculo; }

    // Sin modificador (visible solo en el paquete model): solo lo usan
    // addRevision/removeRevision de Vehiculo, para que los dos lados nunca se desincronicen
    void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
}