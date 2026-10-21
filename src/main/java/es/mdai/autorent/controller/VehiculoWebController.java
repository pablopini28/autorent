package es.mdai.autorent.controller;


import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.VehiculoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/vehiculos")
public class VehiculoWebController {
    private final VehiculoService vehiculoService;
    private final String nombreEmpresa;
    private final int descSemanal;
    private final double fianza;


    public VehiculoWebController(VehiculoService vehiculoService, @Value("${autorent.descuento-semanal}")int descuentoSemanal, @Value("${autorent.fianza}")double fianza,
                                 @Value("${autorent.empresa-nombre}") String nombreEmpresa){
        this.vehiculoService=vehiculoService;
        this.nombreEmpresa=nombreEmpresa;
        this.descSemanal=descuentoSemanal;
        this.fianza=fianza;

    }

    //R6.2
    @GetMapping
    public String listar(@RequestParam (required = false)String filtro, Model model){
        List<Vehiculo> vehiculos;

        if("disponibles".equalsIgnoreCase(filtro)){
            vehiculos=vehiculoService.listar(Optional.of(true));
        } else if("alquilados".equalsIgnoreCase(filtro)) {
            vehiculos=vehiculoService.listar(Optional.of(false));
        }else if("automaticos".equalsIgnoreCase(filtro)){
            vehiculos=vehiculoService.buscarPorTransmision(true);
        }else if("economicos".equalsIgnoreCase(filtro)){
            vehiculos=vehiculoService.buscarMenorPrecio(50.0);
        }else{
            vehiculos=vehiculoService.listar(Optional.empty());
            filtro="todos";
        }

        model.addAttribute("empresaNombre",nombreEmpresa);
        model.addAttribute("filtroActivo", filtro);
        model.addAttribute("vehiculos", vehiculos);


    return "listado";
    }


    //6.4
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model){
        Vehiculo v=vehiculoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado con id: " + id));

        model.addAttribute(v);
        return "detalle";
    }

}
