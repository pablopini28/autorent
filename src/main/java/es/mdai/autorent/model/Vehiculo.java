package es.mdai.autorent.model;

import java.time.LocalDate;

public class Vehiculo {
    private Long id;
    private String marca;
    private String modelo;
    private String matricula;
    private Double precioDia;
    private Integer plazas;
    private boolean disponible;
    private boolean transAutomatica;
    private LocalDate fechaMatriculacion;
    private static final double DESCUENTO_SEMANAL = 0.15;


    public Vehiculo(){

    }


    public Vehiculo(Long id, String marca, String modelo, String matricula, Double precioDia, Integer plazas, boolean deisponible, boolean transAutomatica, LocalDate fechaMatriculacion) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.matricula = matricula;
        this.precioDia = precioDia;
        this.plazas = plazas;
        this.disponible = deisponible;
        this.transAutomatica = transAutomatica;
        this.fechaMatriculacion = fechaMatriculacion;
    }


    /**
     * Calcula la tarifa semanal aplicando un 15% de descuento sobre el precio por dia.
     * Jackson lo expone automaticamente en el JSON mediante este getter.
     */
    public Double getPrecioSemanal() {
        if (this.precioDia == null) {
            return 0.0;
        }
        return Math.round((this.precioDia * 7 * (1 - DESCUENTO_SEMANAL)) * 100.0) / 100.0;
    }

    /**
     * Indica si el vehiculo es apto para familias segun sus plazas.
     */
    public Boolean isVehiculoFamiliar() {
        return this.plazas != null && this.plazas >= 5;
    }


    //Getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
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

    public Double getPrecioDia() {
        return precioDia;
    }

    public void setPrecioDia(Double precioDia) {
        this.precioDia = precioDia;
    }

    public Integer getPlazas() {
        return plazas;
    }

    public void setPlazas(Integer plazas) {
        this.plazas = plazas;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean deisponible) {
        this.disponible = deisponible;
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
}
