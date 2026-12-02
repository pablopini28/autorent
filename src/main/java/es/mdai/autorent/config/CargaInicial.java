package es.mdai.autorent.config;

import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.VehiculoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

@Component
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private final VehiculoRepository vehiculoRepository;

    public CargaInicial(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }


    @Override
    public void run(String... args) {
        long existentes = vehiculoRepository.count();
        if (existentes > 0) {
            log.info("La base de datos ya tiene {} vehículos, no se carga nada", existentes);
            return;
        }

        List<Vehiculo> iniciales = List.of(
                new Vehiculo("Toyota", "Yaris",    "1234ABC", 35.0, 5, true,  false, LocalDate.of(2021, 3, 15),  Combustible.HIBRIDO),
                new Vehiculo("Seat",   "Ibiza",    "2345BCD", 30.0, 5, true,  false, LocalDate.of(2020, 6, 10),  Combustible.GASOLINA),
                new Vehiculo("Seat",   "Leon",     "3456CDF", 45.0, 5, false, true,  LocalDate.of(2022, 1, 20),  Combustible.DIESEL),
                new Vehiculo("Tesla",  "Model 3",  "4567DFG", 90.0, 5, true,  true,  LocalDate.of(2023, 5, 5),   Combustible.ELECTRICO),
                new Vehiculo("Tesla",  "Model Y",  "5678FGH", 110.0, 7, true, true,  LocalDate.of(2024, 2, 12),  Combustible.ELECTRICO),
                new Vehiculo("Ford",   "Focus",    "6789GHJ", 50.0, 5, true,  false, LocalDate.of(2019, 9, 30),  Combustible.DIESEL),
                new Vehiculo("Ford",   "Mustang",  "7890HJK", 140.0, 4, false, true, LocalDate.of(2021, 11, 8),  Combustible.GASOLINA),
                new Vehiculo("Toyota", "Corolla",  "8901JKL", 55.0, 5, true,  true,  LocalDate.of(2022, 7, 25),  Combustible.HIBRIDO)
        );

        vehiculoRepository.saveAll(iniciales);
        log.info("Carga inicial completada: {} vehículos", iniciales.size());
    }
}
