package es.mdai.autorent.dto;

import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Vehiculo;

import java.time.LocalDate;

public record VehiculoDTO(Long id, String marca, String modelo, String matricula,
                          double precioDia, double precioSemanal, int plazas,
                          boolean disponible, boolean transAutomatica,
                          boolean vehiculoFamiliar, LocalDate fechaMatriculacion,
                          Combustible combustible) {

    public static VehiculoDTO desde(Vehiculo v) {
        return new VehiculoDTO(v.getId(), v.getMarca().getNombre(), v.getModelo(),
                v.getMatricula(), v.getPrecioDia(), v.getPrecioSemanal(), v.getPlazas(),
                v.isDisponible(), v.isTransAutomatica(), v.isVehiculoFamiliar(),
                v.getFechaMatriculacion(), v.getCombustible());
    }
}