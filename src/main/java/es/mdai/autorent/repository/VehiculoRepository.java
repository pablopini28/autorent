package es.mdai.autorent.repository;


import es.mdai.autorent.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository <Vehiculo, Long> {
}
