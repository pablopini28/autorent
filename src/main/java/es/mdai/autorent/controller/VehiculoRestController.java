package es.mdai.autorent.controller;


import es.mdai.autorent.dto.RevisionDTO;
import es.mdai.autorent.dto.VehiculoDTO;
import es.mdai.autorent.dto.VehiculoResumen;
import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Revision;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.MarcaService;
import es.mdai.autorent.service.PrecioMinimoException;
import es.mdai.autorent.service.VehiculoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoRestController {

    private final VehiculoService vehiculoService;
    private final MarcaService marcaService;

    private static final Set<String> CAMPOS_ORDENABLES =
            Set.of("id", "modelo", "matricula", "precioDia", "plazas", "fechaMatriculacion");

    public VehiculoRestController(VehiculoService vehiculoService, MarcaService marcaService){
        this.vehiculoService=vehiculoService;
        this.marcaService=marcaService;
    }


    //crea automáticamente una "caja" vacía si disponible es null (cuando no ponen el parámetro),
    // o una caja con el valor si el usuario envió ?disponible=true o ?disponible=false.
    //El offNullable crea el opcional
    @GetMapping
    public PagedModel<VehiculoDTO> listar(
            @RequestParam(required = false) Boolean disponible,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {

        validarOrden(pageable);
        Page<Vehiculo> pagina = vehiculoService.listarPaginado(Optional.ofNullable(disponible), pageable);
        Page<VehiculoDTO> paginaDTO = pagina.map(VehiculoDTO::desde);
        return new PagedModel<>(paginaDTO);
    }

    private void validarOrden(Pageable pageable) {
        for (Sort.Order orden : pageable.getSort()) {
            if (!CAMPOS_ORDENABLES.contains(orden.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "No se puede ordenar por '" + orden.getProperty()
                                + "'. Campos permitidos: " + CAMPOS_ORDENABLES);
            }
        }
    }

    @GetMapping("/{id}")
    public VehiculoDTO buscarPorId(@PathVariable Long id) {
        return vehiculoService.buscarPorId(id)
                .map(VehiculoDTO::desde)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el vehículo con id " + id));
    }

    private List<VehiculoDTO> aDTO(List<Vehiculo> vehiculos) {
        return vehiculos.stream().map(VehiculoDTO::desde).toList();
    }


    @GetMapping("/transmision")
    public List<VehiculoDTO>buscarPorTransmision(@RequestParam(defaultValue = "true") Boolean automatico){
        return aDTO(vehiculoService.buscarPorTransmision(automatico));
    }

    @GetMapping("/economico")
    public List<VehiculoDTO> buscarEconomico(@RequestParam(required = false) Double precioMax){
        if (precioMax == null) {
            return aDTO(vehiculoService.buscarEconomicos());
        }
        return aDTO(vehiculoService.buscarMenorPrecio(precioMax));
    }


    @GetMapping("/buscar")
    public List<VehiculoDTO> buscarPorModelo(@RequestParam String modelo) {
        return aDTO(vehiculoService.buscarPorModelo(modelo));
    }

    @GetMapping("/rango-precio")
    public List<VehiculoDTO> buscarPorRangoPrecio(@RequestParam double min, @RequestParam double max) {
        if (min > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio mínimo no puede ser mayor que el máximo");
        }
        return aDTO(vehiculoService.buscarPorRangoPrecio(min, max));
    }

    @GetMapping("/plazas")
    public List<VehiculoDTO> buscarPorPlazasYCombustible(@RequestParam int plazas,
                                                      @RequestParam Combustible combustible) {
        return aDTO(vehiculoService.buscarPorPlazasYCombustible(plazas, combustible));
    }


    @GetMapping("/disponibles")
    public List<VehiculoDTO> buscarDisponibles(@RequestParam Combustible combustible,
                                            @RequestParam double precioMax) {
        if (precioMax <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio máximo debe ser mayor que 0");
        }
        return aDTO(vehiculoService.buscarDisponiblesPorCombustibleYPrecio(combustible, precioMax));
    }

    @GetMapping("/resumen")
    public List<VehiculoResumen> resumenDisponibles() {
        return vehiculoService.listarResumenDisponibles();
    }


    @GetMapping("/presupuesto-semanal")
    public List<VehiculoDTO> porPresupuestoSemanal(@RequestParam Combustible combustible,
                                                   @RequestParam double presupuesto) {
        if (presupuesto <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El presupuesto debe ser mayor que 0");
        }
        return aDTO(vehiculoService.buscarPorPresupuestoSemanal(combustible, presupuesto));
    }


    /** Rebaja «todo o nada» de todos los vehículos de una marca. */
    @PostMapping("/rebaja")
    public int rebajar(@RequestParam("marca") Long marcaId, @RequestParam double porcentaje) {
        if (porcentaje <= 0 || porcentaje >= 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El porcentaje debe estar entre 0 y 100 (exclusivos)");
        }
        marcaService.buscarPorId(marcaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la marca con id " + marcaId));
        try {
            return marcaService.rebajarVehiculos(marcaId, porcentaje);
        } catch (PrecioMinimoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping("/{id}/revisiones")
    public List<RevisionDTO> revisiones(@PathVariable Long id) {
        Vehiculo v = vehiculoService.buscarConRevisiones(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el vehículo con id " + id));
        return v.getRevisiones().stream().map(RevisionDTO::desde).toList();
    }

    @PostMapping("/{id}/revisiones")
    @ResponseStatus(HttpStatus.CREATED)
    public RevisionDTO anadirRevision(@PathVariable Long id,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                      @RequestParam String descripcion,
                                      @RequestParam double coste,
                                      @RequestParam(required = false) Integer kilometros) {
        if (descripcion.isBlank() || coste < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripción es obligatoria y el coste no puede ser negativo");
        }
        vehiculoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el vehículo con id " + id));
        Revision nueva = vehiculoService.anadirRevision(id, new Revision(fecha, descripcion, coste, kilometros));
        return RevisionDTO.desde(nueva);
    }

    @DeleteMapping("/{id}/revisiones/{revisionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarRevision(@PathVariable Long id, @PathVariable Long revisionId) {
        if (!vehiculoService.quitarRevision(id, revisionId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El vehículo " + id + " no tiene ninguna revisión con id " + revisionId);
        }
    }
}
