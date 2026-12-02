package es.mdai.autorent.service;

import java.time.LocalDate;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.VehiculoRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicLong;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class VehiculoService {

    private static final Logger log = LoggerFactory.getLogger(VehiculoService.class);
    private final VehiculoRepository vehiculoRepository;
    private final double precioEconomico;


    public VehiculoService(VehiculoRepository vehiculoRepository,
                           @Value("${autorent.precio-economico:50}") double precioEconomico) {
        this.vehiculoRepository = vehiculoRepository;
        this.precioEconomico = precioEconomico;
        log.info("VehiculoService iniciado con límite económico de {}€", precioEconomico);
    }


    public List<Vehiculo> listar(Optional<Boolean> disponible) {
        List<Vehiculo> todos = vehiculoRepository.findAll(Sort.by("id"));
        // De momento filtramos en Java; el nivel 3 lo pasa a la base de datos.
        if (disponible.isPresent()) {
            return todos.stream()
                    .filter(v -> v.isDisponible() == disponible.get())
                    .toList();
        }
        return todos;
    }


    public Optional<Vehiculo>buscarPorId(Long id){
        return vehiculoRepository.findById(id);
    }

    //Filtrar por coche automatico
    public List<Vehiculo> buscarPorTransmision(boolean automatica) {
        return vehiculoRepository.findAll().stream()
                .filter(v -> v.isTransAutomatica() == automatica)
                .toList();
    }

    //Vehiculos disponibles por debajo de un precio
    public List<Vehiculo> buscarMenorPrecio(Double maxPrecio) {
        return vehiculoRepository.findAll().stream()
                .filter(v -> v.isDisponible() && v.getPrecioDia() <= maxPrecio)
                .toList();
    }


    public List<Vehiculo> buscarEconomicos() {
        return buscarMenorPrecio(precioEconomico);
    }

    public Vehiculo guardar(Vehiculo vehiculo) {
        Vehiculo guardado = vehiculoRepository.save(vehiculo);
        log.info("Nuevo vehículo guardado: id={}, modelo={}", guardado.getId(), guardado.getModelo());
        return guardado;
    }

}




