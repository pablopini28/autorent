package es.mdai.autorent.repository;


import es.mdai.autorent.dto.VehiculoResumen;
import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository extends JpaRepository <Vehiculo, Long> {

    @Override
    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "marca")
    Optional<Vehiculo> findById(Long id);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByDisponibleOrderByIdAsc(boolean disponible);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByTransAutomatica(boolean transAutomatica);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByDisponibleTrueAndPrecioDiaLessThanEqual(double precioMax);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByModeloContainingIgnoreCase(String texto);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByPrecioDiaBetweenOrderByPrecioDiaAsc(double min, double max);

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByPlazasGreaterThanEqualAndCombustible(int plazas, Combustible combustible);

    List<VehiculoResumen> findByDisponibleTrueOrderByPrecioDiaAsc();

    @EntityGraph(attributePaths = "marca")
    List<Vehiculo> findByMarcaNombreIgnoreCase(String nombre);

    @Override
    @EntityGraph(attributePaths = "marca")
    Page<Vehiculo> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "marca")
    Page<Vehiculo> findByDisponible(boolean disponible, Pageable pageable);

    @EntityGraph(attributePaths = "marca")
    Page<Vehiculo> findByTransAutomatica(boolean transAutomatica, Pageable pageable);

    @EntityGraph(attributePaths = "marca")
    Page<Vehiculo> findByDisponibleTrueAndPrecioDiaLessThanEqual(double precioMax, Pageable pageable);

    @EntityGraph(attributePaths = "marca")
    Page<Vehiculo> findByMarcaNombreIgnoreCase(String nombre, Pageable pageable);

    List<Vehiculo> findByMarcaIdOrderByPrecioDiaDesc(Long marcaId);

    @Query("""
       select v from Vehiculo v
       join fetch v.marca m
       where m.id = :marcaId
       order by v.id
       """)
    List<Vehiculo> buscarPorMarcaId(@Param("marcaId") Long marcaId);

    @Query("""
       select v from Vehiculo v
       join fetch v.marca m
       where v.disponible = true
         and v.combustible = :combustible
         and v.precioDia <= :precioMax
       order by v.precioDia asc
       """)
    List<Vehiculo> buscarDisponiblesPorCombustibleYPrecio(@Param("combustible") Combustible combustible,
                                                          @Param("precioMax") double precioMax);

    // No se puede escribir como derivada: filtra por el precio semanal, que no es una
    // columna sino un cálculo sobre precioDia (valor calculado de la entidad).
    @Query("""
       select v from Vehiculo v
       join fetch v.marca
       where v.disponible = true
         and v.combustible = :combustible
         and v.precioDia * 7 * :factor <= :presupuesto
       order by v.precioDia asc
       """)
    List<Vehiculo> buscarPorPresupuestoSemanal(@Param("combustible") Combustible combustible,
                                               @Param("presupuesto") double presupuesto,
                                               @Param("factor") double factor);


    // Ficha completa en una sola consulta: vehículo + marca + revisiones.
    // left join: un vehículo sin revisiones también debe aparecer.
    @Query("""
       select v from Vehiculo v
       join fetch v.marca
       left join fetch v.revisiones
       where v.id = :id
       """)
    Optional<Vehiculo> buscarConRevisiones(@Param("id") Long id);
}
