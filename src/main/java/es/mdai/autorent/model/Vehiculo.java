package es.mdai.autorent.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.*;


@Entity
@Table(name= "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @Column(nullable = false, length = 50)
    private String modelo;

    @Column(nullable = false, unique = true, length = 10)
    private String matricula;

    @Column(nullable = false)
    private double precioDia;

    private int plazas;

    private boolean disponible;

    private boolean transAutomatica;

    private LocalDate fechaMatriculacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Combustible combustible;

    // Lado inverso: mappedBy indica que la FK la gestiona Revision.vehiculo.
    // cascade ALL: al guardar el vehículo se guardan sus revisiones nuevas.
    // orphanRemoval: una revisión que se quita de la lista se borra de la base de datos.
    @OneToMany(mappedBy = "vehiculo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha desc")
    private List<Revision> revisiones = new ArrayList<>();

    public static final double DESCUENTO_SEMANAL = 0.15;


    public Vehiculo(){

    }


    public Vehiculo(Marca marca, String modelo, String matricula, double precioDia, int plazas, boolean disponible, boolean transAutomatica, LocalDate fechaMatriculacion, Combustible combustible) {
        this.marca = marca;
        this.modelo = modelo;
        this.matricula = matricula;
        this.precioDia = precioDia;
        this.plazas = plazas;
        this.disponible = disponible;
        this.transAutomatica = transAutomatica;
        this.fechaMatriculacion = fechaMatriculacion;
        this.combustible=combustible;
    }


    /**
     * Calcula la tarifa semanal aplicando un 15% de descuento sobre el precio por dia.
     * Jackson lo expone automaticamente en el JSON mediante este getter.
     */
    public Double getPrecioSemanal() {
        return Math.round((this.precioDia * 7 * (1 - DESCUENTO_SEMANAL)) * 100.0) / 100.0;
    }

    /** Vista de solo lectura: para modificar la lista hay que usar addRevision/removeRevision. */
    public List<Revision> getRevisiones() {
        return Collections.unmodifiableList(revisiones);
    }

    /** Añade una revisión actualizando los dos lados de la relación. */
    public void addRevision(Revision revision) {
        revisiones.add(revision);
        revision.setVehiculo(this);
    }

    /** Quita una revisión de los dos lados; orphanRemoval la borra al hacer commit. */
    public void removeRevision(Revision revision) {
        revisiones.remove(revision);
        revision.setVehiculo(null);
    }

    /**
     * Indica si el vehiculo es apto para familias segun sus plazas.
     */
    public Boolean isVehiculoFamiliar() {
        return this.plazas >= 5;
    }


    //Getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }


    public double getPrecioDia() { return precioDia; }

    public void setPrecioDia(double precioDia) { this.precioDia = precioDia; }

    public int getPlazas() { return plazas; }

    public void setPlazas(int plazas) { this.plazas = plazas; }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean isTransAutomatica() {
        return transAutomatica;
    }

    public void setTransAutomatica(boolean transAutomatica) {
        this.transAutomatica = transAutomatica;
    }

    public LocalDate getFechaMatriculacion() {
        return fechaMatriculacion;
    }

    public void setFechaMatriculacion(LocalDate fechaMatriculacion) {
        this.fechaMatriculacion = fechaMatriculacion;
    }

    public Combustible getCombustible() {
        return combustible;
    }

    public void setCombustible(Combustible combustible) {
        this.combustible = combustible;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }
}
