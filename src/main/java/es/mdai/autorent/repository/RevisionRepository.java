package es.mdai.autorent.repository;

import es.mdai.autorent.dto.ResumenMantenimiento;
import es.mdai.autorent.model.Revision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RevisionRepository extends JpaRepository<Revision, Long> {

    // count y sum en una sola consulta; coalesce evita null cuando no hay revisiones
    @Query("""
           select new es.mdai.autorent.dto.ResumenMantenimiento(count(r), coalesce(sum(r.coste), 0.0))
           from Revision r
           where r.vehiculo.id = :vehiculoId
           """)
    ResumenMantenimiento resumenDeVehiculo(@Param("vehiculoId") Long vehiculoId);
}