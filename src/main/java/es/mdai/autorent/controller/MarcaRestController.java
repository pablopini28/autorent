package es.mdai.autorent.controller;

import es.mdai.autorent.dto.MarcaDTO;
import es.mdai.autorent.dto.VehiculoDTO;
import es.mdai.autorent.model.Marca;
import es.mdai.autorent.service.MarcaService;
import es.mdai.autorent.service.PrecioMinimoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/marcas")
public class MarcaRestController {

    private final MarcaService marcaService;

    public MarcaRestController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    @GetMapping
    public List<MarcaDTO> listar() {
        return marcaService.listar().stream().map(MarcaDTO::desde).toList();
    }

    @GetMapping("/{id}/vehiculos")
    public List<VehiculoDTO> vehiculosDeMarca(@PathVariable Long id) {
        Marca marca = marcaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la marca con id " + id));
        return marcaService.vehiculosDeMarca(marca.getId()).stream()
                .map(VehiculoDTO::desde)
                .toList();
    }

    @PostMapping("/{id}/rebaja")
    public int rebajar(@PathVariable Long id, @RequestParam double porcentaje) {

        if (porcentaje <= 0 || porcentaje >= 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El porcentaje debe estar entre 0 y 100 (exclusivos)");
        }

        marcaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la marca con id " + id));

        try {
            return marcaService.rebajarVehiculos(id, porcentaje);
        } catch (PrecioMinimoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
}