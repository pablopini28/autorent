package es.mdai.autorent.controller;

import es.mdai.autorent.dto.MarcaDTO;
import es.mdai.autorent.dto.VehiculoDTO;
import es.mdai.autorent.model.Marca;
import es.mdai.autorent.service.MarcaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
}