package es.mdai.autorent.controller;


import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.VehiculoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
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
    @GetMapping("/")
    public String redireccionarInicio() {
        return "redirect:/vehiculos";
    }


    //R6.2
    @GetMapping("/vehiculos")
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
    @GetMapping("/vehiculos/{id}")
    public String detalle(@PathVariable Long id, Model model){
        Vehiculo v=vehiculoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado con id: " + id));

        model.addAttribute(v);
        return "detalle";
    }

    @GetMapping("/vehiculos/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("vehiculo", new Vehiculo());
        model.addAttribute("nombreTienda", nombreEmpresa);
        return "nuevo-vehiculo";//templates/nuevo-vehiculo.html
    }

    @PostMapping("/vehiculos/nuevo")
    public String guardarNuevo(@ModelAttribute Vehiculo vehiculo, RedirectAttributes
            redirectAttributes, Model model) {

        if(vehiculo.getPrecioDia()<0){
            model.addAttribute("error", "El precio no puede ser negativo.");
            model.addAttribute("nombreEmpresa", nombreEmpresa);

            return "nuevo-juego";
        }

        Vehiculo guardado = vehiculoService.anadir(vehiculo);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡" + guardado.getModelo() + " se ha añadido al catálogo con el id " + guardado.getId() +
                        "!");
        return "redirect:/vehiculos";
    }




}
