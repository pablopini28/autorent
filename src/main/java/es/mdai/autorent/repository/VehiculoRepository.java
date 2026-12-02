package es.mdai.autorent.repository;


import es.mdai.autorent.dto.VehiculoResumen;
import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehiculoRepository extends JpaRepository <Vehiculo, Long> {

    List<Vehiculo> findByDisponibleOrderByIdAsc(boolean disponible);

    List<Vehiculo> findByTransAutomatica(boolean transAutomatica);

    List<Vehiculo> findByDisponibleTrueAndPrecioDiaLessThanEqual(double precioMax);

    List<Vehiculo> findByModeloContainingIgnoreCase(String texto);

    List<Vehiculo> findByPrecioDiaBetweenOrderByPrecioDiaAsc(double min, double max);

    List<Vehiculo> findByPlazasGreaterThanEqualAndCombustible(int plazas, Combustible combustible);

    List<VehiculoResumen> findByDisponibleTrueOrderByPrecioDiaAsc();

    @Query("""
       select v from Vehiculo v
       where v.disponible = true
         and v.combustible = :combustible
         and v.precioDia <= :precioMax
       order by v.precioDia asc
       """)
    List<Vehiculo> buscarDisponiblesPorCombustibleYPrecio(@Param("combustible") Combustible combustible,
                                                          @Param("precioMax") double precioMax);
}
