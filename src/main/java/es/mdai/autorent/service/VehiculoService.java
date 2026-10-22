package es.mdai.autorent.service;

import java.time.LocalDate;
import es.mdai.autorent.model.Vehiculo;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicLong;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class VehiculoService {
    private static final Logger log = LoggerFactory.getLogger(VehiculoService.class);

    private final List<Vehiculo> vehiculos = new CopyOnWriteArrayList<>();
    private final AtomicLong contadorId = new AtomicLong(1);

    //R5.2
    private final int descuentoSemanal;
    private final double fianza;
    private final String nombreEmpresa;


public VehiculoService(@Value("${autorent.descuento-semanal}")int descuentoSemanal, @Value("${autorent.fianza}")double fianza,
                       @Value("${autorent.empresa-nombre}") String nombreEmpresa){
    this.descuentoSemanal=descuentoSemanal;
    this.fianza=fianza;
    this.nombreEmpresa=nombreEmpresa;
    inicializarDatos();

    log.info("VehiculoService iniciado para '{}' con fianza de {}€ y descuento semanal del {}%",
            nombreEmpresa, fianza, descuentoSemanal);
}


    private void inicializarDatos(){
            guardar(new Vehiculo(null, "Toyota", "Yaris", "1234-BBB", 28.0, 5, true, false, LocalDate.of(2023, 3, 15)));
            guardar(new Vehiculo(null, "Seat", "Ibiza", "5678-CCC", 32.0, 5, true, false, LocalDate.of(2022, 7, 20)));
            guardar(new Vehiculo(null, "Volkswagen", "Golf", "9012-DDD", 45.0, 5, false, true, LocalDate.of(2023, 11, 5)));
            guardar(new Vehiculo(null, "Renault", "Clio", "3456-FFF", 25.0, 5, true, false, LocalDate.of(2021, 5, 10)));
            guardar(new Vehiculo(null, "Tesla", "Model 3", "7890-GGG", 85.0, 5, true, true, LocalDate.of(2024, 1, 18)));
            guardar(new Vehiculo(null, "Peugeot", "3008", "2345-HHH", 55.0, 5, false, true, LocalDate.of(2022, 9, 30)));
            guardar(new Vehiculo(null, "Fiat", "500", "6789-JJJ", 22.0, 4, true, false, LocalDate.of(2021, 12, 12)));
            guardar(new Vehiculo(null, "Mercedes-Benz", "Clase A", "0123-KKK", 70.0, 5, true, true, LocalDate.of(2023, 8, 22)));
    }

    public Vehiculo guardar(Vehiculo v){
        if(v.getId()==null){
            v.setId(contadorId.getAndIncrement());
        }
        vehiculos.add(v);
        return v;
    }

    //Este metodo representa si el usuario ha decidido aplicar un filtro o no
    //Si el uuario no pasa ningun filtro: /api/vehiculos, entra en el else devuelve la lista completa
    //Si el usuario si pasa un filtro api/vehiculos?disponible=true, que entra dentro del if

    public List<Vehiculo> listar(Optional<Boolean> disponible) {
        if (disponible.isPresent()) {
            return vehiculos.stream()
                    .filter(v -> v.isDisponible()==disponible.get())
                    .toList();
        }
        return List.copyOf(vehiculos);
    }


    public Optional<Vehiculo>buscarPorId(Long id){
        return vehiculos.stream()
                .filter(v->v.getId().equals(id))
                .findFirst();
    }

    //Filtrar por coche automatico
    public List<Vehiculo> buscarPorTransmision(boolean automatica){
        return vehiculos.stream()
                .filter(v->v.isTransAutomatica()==automatica)
                .toList();
    }

    //Vehiculos disponibles por debajo de un precio
    public List<Vehiculo>buscarMenorPrecio(Double maxPrecio){
        return vehiculos.stream()
                .filter(v->Boolean.TRUE.equals(v.isDisponible())&&v.getPrecioDia()<=maxPrecio)
                        .toList();
    }

    //5.3
    //*100 y /100 para los decimales
    public double calcularPrecioSemanal(Vehiculo v) {
        double totalSinDescuento = v.getPrecioDia() * 7;
        double factorDescuento = (100.0 - this.descuentoSemanal) / 100.0;
        return Math.round((totalSinDescuento * factorDescuento) * 100.0) / 100.0;
    }


    public synchronized Vehiculo anadir(Vehiculo nuevo) {
        long siguienteId = vehiculos.stream()
                .mapToLong(Vehiculo::getId)
                .max()
                .orElse(0) + 1;
        nuevo.setId(siguienteId);
        calcularPrecioSemanal(nuevo);
        vehiculos.add(nuevo);
        log.info("Nuevo vehiculo añadido: {}", nuevo);
        return nuevo;
    }


}




