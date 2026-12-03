package es.mdai.autorent.service;

import es.mdai.autorent.model.Marca;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.MarcaRepository;
import es.mdai.autorent.repository.VehiculoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final VehiculoRepository vehiculoRepository;

    public MarcaService(MarcaRepository marcaRepository, VehiculoRepository vehiculoRepository) {
        this.marcaRepository = marcaRepository;
        this.vehiculoRepository = vehiculoRepository;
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