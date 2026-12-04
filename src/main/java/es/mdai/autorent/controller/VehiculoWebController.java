package es.mdai.autorent.controller;


import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Marca;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.service.MarcaService;
import es.mdai.autorent.service.VehiculoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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


    @GetMapping("/vehiculos/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Vehiculo v = vehiculoService.buscarConRevisiones(id)                      // ← 1. cambia buscarPorId por buscarConRevisiones
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "..."));
        model.addAttribute(v);
        model.addAttribute("fianza", fianza);
        model.addAttribute("resumen", vehiculoService.resumenMantenimiento(id));  // ← 2. añade esta línea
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

    private static final int TAMANO_PAGINA = 4;

    @GetMapping("/vehiculos")
    public String listar(@RequestParam(defaultValue = "todos") String filtro,
                         @RequestParam(required = false) String marca,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {

        Pageable pageable = PageRequest.of(Math.max(page, 0), TAMANO_PAGINA, Sort.by("id"));

        Page<Vehiculo> pagina;
        if (marca != null && !marca.isBlank()) {
            pagina = vehiculoService.buscarPorMarca(marca, pageable);
        } else {
            if ("disponibles".equalsIgnoreCase(filtro)) {
                pagina = vehiculoService.listarPaginado(Optional.of(true), pageable);
            } else if ("alquilados".equalsIgnoreCase(filtro)) {
                pagina = vehiculoService.listarPaginado(Optional.of(false), pageable);
            } else if ("automaticos".equalsIgnoreCase(filtro)) {
                pagina = vehiculoService.buscarPorTransmision(true, pageable);
            } else if ("economicos".equalsIgnoreCase(filtro)) {
                pagina = vehiculoService.buscarEconomicos(pageable);
            } else {
                pagina = vehiculoService.listarPaginado(Optional.empty(), pageable);
                filtro = "todos";
            }
        }

        model.addAttribute("vehiculos", pagina.getContent());
        model.addAttribute("pagina", pagina);
        model.addAttribute("filtro", filtro);
        model.addAttribute("marcaActiva", marca);
        model.addAttribute("marcas", marcaService.listar());
        model.addAttribute("empresaNombre", nombreEmpresa);
        return "listado";
    }



}
