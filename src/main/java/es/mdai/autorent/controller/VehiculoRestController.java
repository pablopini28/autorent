package es.mdai.autorent.controller;


import es.mdai.autorent.dto.VehiculoResumen;
import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.VehiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoRestController {

    private final VehiculoService vehiculoService;


    public VehiculoRestController(VehiculoService vehiculoService){
        this.vehiculoService=vehiculoService;
    }


    //crea automáticamente una "caja" vacía si disponible es null (cuando no ponen el parámetro),
    // o una caja con el valor si el usuario envió ?disponible=true o ?disponible=false.
    //El offNullable crea el opcional
    @GetMapping
    public List<Vehiculo>listar(@RequestParam (required = false)Boolean disponible){
        return vehiculoService.listar(Optional.ofNullable(disponible));
    }

    //orElseThrow: Si hay valor, lo saca; si está vacío, lanza la excepción que le pidas.
    @GetMapping("/{id}")
    public  Vehiculo buscarPorId(@PathVariable Long id){
        return vehiculoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado con id: " + id));
    }


    @GetMapping("/transmision")
    public List<Vehiculo>buscarPorTransmision(@RequestParam(defaultValue = "true") Boolean automatico){
        return vehiculoService.buscarPorTransmision(automatico);
    }

    @GetMapping("/economico")
    public List<Vehiculo> buscarEconomico(@RequestParam(required = false) Double precioMax){
        if (precioMax == null) {
            return vehiculoService.buscarEconomicos();
        }
        return vehiculoService.buscarMenorPrecio(precioMax);
    }


    @GetMapping("/buscar")
    public List<Vehiculo> buscarPorModelo(@RequestParam String modelo) {
        return vehiculoService.buscarPorModelo(modelo);
    }

    @GetMapping("/rango-precio")
    public List<Vehiculo> buscarPorRangoPrecio(@RequestParam double min, @RequestParam double max) {
        if (min > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio mínimo no puede ser mayor que el máximo");
        }
        return vehiculoService.buscarPorRangoPrecio(min, max);
    }

    @GetMapping("/plazas")
    public List<Vehiculo> buscarPorPlazasYCombustible(@RequestParam int plazas,
                                                      @RequestParam Combustible combustible) {
        return vehiculoService.buscarPorPlazasYCombustible(plazas, combustible);
    }


    @GetMapping("/disponibles")
    public List<Vehiculo> buscarDisponibles(@RequestParam Combustible combustible,
                                            @RequestParam double precioMax) {
        if (precioMax <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio máximo debe ser mayor que 0");
        }
        return vehiculoService.buscarDisponiblesPorCombustibleYPrecio(combustible, precioMax);
    }

    @GetMapping("/resumen")
    public List<VehiculoResumen> resumenDisponibles() {
        return vehiculoService.listarResumenDisponibles();
    }

}
