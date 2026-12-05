package es.mdai.autorent.service;

import es.mdai.autorent.dto.ResumenMantenimiento;
import es.mdai.autorent.dto.VehiculoResumen;
import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Revision;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.RevisionRepository;
import es.mdai.autorent.repository.VehiculoRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VehiculoService {

    private static final Logger log = LoggerFactory.getLogger(VehiculoService.class);
    private final VehiculoRepository vehiculoRepository;
    private final double precioEconomico;
    private final RevisionRepository revisionRepository;


    public VehiculoService(VehiculoRepository vehiculoRepository, RevisionRepository revisionRepository,
                           @Value("${autorent.precio-economico:50}") double precioEconomico) {
        this.vehiculoRepository = vehiculoRepository;
        this.precioEconomico = precioEconomico;
        this.revisionRepository=revisionRepository;
        log.info("VehiculoService iniciado con límite económico de {}€", precioEconomico);
    }


    public List<Vehiculo> listar(Optional<Boolean> disponible) {
        if (disponible.isPresent()) {
            return vehiculoRepository.findByDisponibleOrderByIdAsc(disponible.get());
        }
        return vehiculoRepository.findAll(Sort.by("id"));
    }


    public Optional<Vehiculo>buscarPorId(Long id){
        return vehiculoRepository.findById(id);
    }

    //Filtrar por coche automatico
    public List<Vehiculo> buscarPorTransmision(boolean automatica) {
        return vehiculoRepository.findByTransAutomatica(automatica);
    }

    //Vehiculos disponibles por debajo de un precio
    public List<Vehiculo> buscarMenorPrecio(Double maxPrecio) {
        return vehiculoRepository.findByDisponibleTrueAndPrecioDiaLessThanEqual(maxPrecio);
    }


    public List<Vehiculo> buscarEconomicos() {
        return buscarMenorPrecio(precioEconomico);
    }

    @Transactional
    public Vehiculo guardar(Vehiculo vehiculo) {
        Vehiculo guardado = vehiculoRepository.save(vehiculo);
        log.info("Nuevo vehículo guardado: id={}, modelo={}", guardado.getId(), guardado.getModelo());
        return guardado;
    }

    public List<Vehiculo> buscarPorModelo(String texto) {
        return vehiculoRepository.findByModeloContainingIgnoreCase(texto);
    }

    public List<Vehiculo> buscarPorRangoPrecio(double min, double max) {
        return vehiculoRepository.findByPrecioDiaBetweenOrderByPrecioDiaAsc(min, max);
    }

    public List<Vehiculo> buscarPorPlazasYCombustible(int plazas, Combustible combustible) {
        return vehiculoRepository.findByPlazasGreaterThanEqualAndCombustible(plazas, combustible);
    }


    public List<Vehiculo> buscarDisponiblesPorCombustibleYPrecio(Combustible combustible, double precioMax) {
        return vehiculoRepository.buscarDisponiblesPorCombustibleYPrecio(combustible, precioMax);
    }


    public List<VehiculoResumen> listarResumenDisponibles() {
        return vehiculoRepository.findByDisponibleTrueOrderByPrecioDiaAsc();
    }

    public List<Vehiculo> buscarPorMarca(String nombre) {
        return vehiculoRepository.findByMarcaNombreIgnoreCase(nombre);
    }

    public Page<Vehiculo> listarPaginado(Optional<Boolean> disponible, Pageable pageable) {
        if (disponible.isPresent()) {
            return vehiculoRepository.findByDisponible(disponible.get(), pageable);
        }
        return vehiculoRepository.findAll(pageable);
    }

    public Page<Vehiculo> buscarPorTransmision(boolean automatica, Pageable pageable) {
        return vehiculoRepository.findByTransAutomatica(automatica, pageable);
    }

    public Page<Vehiculo> buscarMenorPrecio(Double maxPrecio, Pageable pageable) {
        return vehiculoRepository.findByDisponibleTrueAndPrecioDiaLessThanEqual(maxPrecio, pageable);
    }

    public Page<Vehiculo> buscarEconomicos(Pageable pageable) {
        return buscarMenorPrecio(precioEconomico, pageable);
    }

    public Page<Vehiculo> buscarPorMarca(String nombre, Pageable pageable) {
        return vehiculoRepository.findByMarcaNombreIgnoreCase(nombre, pageable);
    }

    public List<Vehiculo> buscarPorPresupuestoSemanal(Combustible combustible, double presupuesto) {
        // Mismo factor que getPrecioSemanal(): 7 días con el descuento semanal aplicado
        double factor = 1 - Vehiculo.DESCUENTO_SEMANAL;
        return vehiculoRepository.buscarPorPresupuestoSemanal(combustible, presupuesto, factor);
    }

    /** Vehículo con su marca y sus revisiones cargadas (una sola consulta). */
    public Optional<Vehiculo> buscarConRevisiones(Long id) {
        return vehiculoRepository.buscarConRevisiones(id);
    }

    /** Número de revisiones y coste total de mantenimiento, calculados con JPQL. */
    public ResumenMantenimiento resumenMantenimiento(Long id) {
        return revisionRepository.resumenDeVehiculo(id);
    }

    /** Añade una revisión a un vehículo. Se guarda en cascada, sin llamar a save() sobre ella. */
    @Transactional
    public Revision anadirRevision(Long vehiculoId, Revision revision) {
        Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId).orElseThrow();
        vehiculo.addRevision(revision);
        // flush: fuerza el insert ya, para que la revisión tenga id y el controlador pueda devolverlo
        vehiculoRepository.flush();
        return revision;
    }

    /**
     * Quita una revisión de su vehículo. No se llama a delete(): al sacarla de la lista
     * queda huérfana y orphanRemoval la borra de la base de datos al hacer commit.
     * Devuelve false si no existe o pertenece a otro vehículo.
     */
    @Transactional
    public boolean quitarRevision(Long vehiculoId, Long revisionId) {
        Optional<Revision> encontrada = revisionRepository.findById(revisionId)
                .filter(r -> r.getVehiculo().getId().equals(vehiculoId));
        encontrada.ifPresent(r -> r.getVehiculo().removeRevision(r));
        return encontrada.isPresent();
    }
}




