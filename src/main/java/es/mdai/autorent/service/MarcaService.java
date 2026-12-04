package es.mdai.autorent.service;

import es.mdai.autorent.model.Marca;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.MarcaRepository;
import es.mdai.autorent.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly=true)
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final double precioMinimo;

    public MarcaService(MarcaRepository marcaRepository, VehiculoRepository vehiculoRepository,  @Value("${autorent.precio-minimo:25}") double precioMinimo) {
        this.marcaRepository = marcaRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.precioMinimo=precioMinimo;
    }

    @Transactional
    public int rebajarVehiculos(Long marcaId, double porcentaje) {
        List<Vehiculo> vehiculos = vehiculoRepository.findByMarcaIdOrderByPrecioDiaDesc(marcaId);

        for (Vehiculo v : vehiculos) {
            double nuevoPrecio = Math.round(v.getPrecioDia() * (1 - porcentaje / 100) * 100.0) / 100.0;
            if (nuevoPrecio < precioMinimo) {
                throw new PrecioMinimoException("No se puede rebajar " + v.getModelo()
                        + ": quedaría a " + nuevoPrecio + " €, por debajo del mínimo de "
                        + precioMinimo + " €");
            }
            v.setPrecioDia(nuevoPrecio);
        }
        return vehiculos.size();
    }

    public List<Marca> listar() {
        return marcaRepository.findAll(Sort.by("nombre"));
    }

    public Optional<Marca> buscarPorId(Long id) {
        return marcaRepository.findById(id);
    }

    public List<Vehiculo> vehiculosDeMarca(Long marcaId) {
        return vehiculoRepository.buscarPorMarcaId(marcaId);
    }
}