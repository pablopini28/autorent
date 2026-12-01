package es.mdai.autorent.controller;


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

}
