package es.mdai.autorent.dto;

import es.mdai.autorent.model.Revision;
import java.time.LocalDate;

/** Revisión para la API: sin referencia al vehículo, así el JSON no tiene ciclos. */
public record RevisionDTO(Long id, LocalDate fecha, String descripcion, double coste, Integer kilometros) {

    public static RevisionDTO desde(Revision r) {
        return new RevisionDTO(r.getId(), r.getFecha(), r.getDescripcion(), r.getCoste(), r.getKilometros());
    }
}