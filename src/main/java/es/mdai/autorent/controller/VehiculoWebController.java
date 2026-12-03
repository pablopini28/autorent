package es.mdai.autorent.controller;


import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Marca;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.MarcaService;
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
    private final double fianza;
    private final MarcaService marcaService;


    public VehiculoWebController(VehiculoService vehiculoService, MarcaService marcaService, @Value("${autorent.fianza}")double fianza,
                                 @Value("${autorent.empresa-nombre}") String nombreEmpresa){
        this.vehiculoService=vehiculoService;
        this.marcaService=marcaService;
        this.nombreEmpresa=nombreEmpresa;
        this.fianza=fianza;
    }


    //6.4
    @GetMapping("/vehiculos/{id}")
    public String detalle(@PathVariable Long id, Model model){
        Vehiculo v=vehiculoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado con id: " + id));

        model.addAttribute("fianza", fianza);
        model.addAttribute("vehiculo", v);
        return "detalle";
    }

    @GetMapping("/vehiculos/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("vehiculo", new Vehiculo());
        model.addAttribute("combustibles", Combustible.values());
        model.addAttribute("empresaNombre", nombreEmpresa);
        model.addAttribute("marcas", marcaService.listar());
        return "nuevo-vehiculo";//templates/nuevo-vehiculo.html
    }


    private void cargarOpcionesFormulario(Model model, Long marcaId) {
        model.addAttribute("marcas", marcaService.listar());
        model.addAttribute("combustibles", Combustible.values());
        model.addAttribute("marcaId", marcaId);
        model.addAttribute("empresaNombre", nombreEmpresa);
    }


    @PostMapping("/vehiculos/nuevo")
    public String guardarNuevo(@ModelAttribute Vehiculo vehiculo,  @RequestParam(required = false) Long marcaId, RedirectAttributes
            redirectAttributes, Model model) {

        Marca marca = (marcaId == null) ? null : marcaService.buscarPorId(marcaId).orElse(null);
        if (marca == null) {
            model.addAttribute("error", "Debes seleccionar una marca válida");
            cargarOpcionesFormulario(model, marcaId);
            return "nuevo-vehiculo";
        }
        vehiculo.setMarca(marca);


        if(vehiculo.getPrecioDia()<0){
            model.addAttribute("error", "El precio es obligatorio y no puede ser negativo.");
            model.addAttribute("empresaNombre", nombreEmpresa);

            return "nuevo-vehiculo";
        }

        if(vehiculo.getCombustible()==null){
            model.addAttribute("error", "El combustible es obligatorio.");
            model.addAttribute("empresaNombre", nombreEmpresa);

            return "nuevo-vehiculo";
        }



        Vehiculo guardado = vehiculoService.guardar(vehiculo);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡" + guardado.getModelo() + " se ha añadido al catálogo con el id " + guardado.getId() +
                        "!");
        return "redirect:/vehiculos";
    }

    @GetMapping("/vehiculos")
    public String listar(@RequestParam(defaultValue = "todos") String filtro,
                         @RequestParam(required = false) String marca,
                         Model model) {
        List<Vehiculo> vehiculos;
        if (marca != null && !marca.isBlank()) {
            vehiculos = vehiculoService.buscarPorMarca(marca);
        } else {
            if ("disponibles".equalsIgnoreCase(filtro)) {
                vehiculos = vehiculoService.listar(Optional.of(true));
            } else if ("alquilados".equalsIgnoreCase(filtro)) {
                vehiculos = vehiculoService.listar(Optional.of(false));
            } else if ("automaticos".equalsIgnoreCase(filtro)) {
                vehiculos = vehiculoService.buscarPorTransmision(true);
            } else if ("economicos".equalsIgnoreCase(filtro)) {
                vehiculos = vehiculoService.buscarEconomicos();
            } else {
                vehiculos = vehiculoService.listar(Optional.empty());
                filtro = "todos";
            }
        }

        model.addAttribute("vehiculos", vehiculos);
        model.addAttribute("filtro", filtro);
        model.addAttribute("marcaActiva", marca);
        model.addAttribute("marcas", marcaService.listar());
        model.addAttribute("empresaNombre", nombreEmpresa);
        return "listado";
    }



}
