package es.mdai.autorent.config;

import es.mdai.autorent.model.Combustible;
import es.mdai.autorent.model.Marca;
import es.mdai.autorent.model.Revision;
import es.mdai.autorent.model.Vehiculo;
import es.mdai.autorent.repository.MarcaRepository;
import es.mdai.autorent.repository.VehiculoRepository;
import jakarta.transaction.Transactional;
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

    private final MarcaRepository marcaRepository;

    public CargaInicial(VehiculoRepository vehiculoRepository, MarcaRepository marcaRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.marcaRepository = marcaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        long existentes = vehiculoRepository.count();
        if (existentes > 0) {
            log.info("La base de datos ya tiene {} vehículos, no se carga nada", existentes);
            return;
        }

        Marca toyota = new Marca("Toyota", "Japón", 1937);
        Marca seat   = new Marca("Seat", "España", 1950);
        Marca tesla  = new Marca("Tesla", "Estados Unidos", 2003);
        Marca ford   = new Marca("Ford", "Estados Unidos", 1903);
        marcaRepository.saveAll(List.of(toyota, seat, tesla, ford));

        List<Vehiculo> iniciales = List.of(
                new Vehiculo(toyota, "Yaris",   "1234ABC", 35.0,  5, true,  false, LocalDate.of(2021, 3, 15), Combustible.HIBRIDO),
                new Vehiculo(seat,   "Ibiza",   "2345BCD", 30.0,  5, true,  false, LocalDate.of(2020, 6, 10), Combustible.GASOLINA),
                new Vehiculo(seat,   "Leon",    "3456CDF", 45.0,  5, false, true,  LocalDate.of(2022, 1, 20), Combustible.DIESEL),
                new Vehiculo(tesla,  "Model 3", "4567DFG", 90.0,  5, true,  true,  LocalDate.of(2023, 5, 5),  Combustible.ELECTRICO),
                new Vehiculo(tesla,  "Model Y", "5678FGH", 110.0, 7, true,  true,  LocalDate.of(2024, 2, 12), Combustible.ELECTRICO),
                new Vehiculo(ford,   "Focus",   "6789GHJ", 50.0,  5, true,  false, LocalDate.of(2019, 9, 30), Combustible.DIESEL),
                new Vehiculo(ford,   "Mustang", "7890HJK", 140.0, 4, false, true,  LocalDate.of(2021, 11, 8), Combustible.GASOLINA),
                new Vehiculo(toyota, "Corolla", "8901JKL", 55.0,  5, true,  true,  LocalDate.of(2022, 7, 25), Combustible.HIBRIDO)
        );
        // Referencias a los vehículos de la lista, en el orden en que se crearon arriba
        Vehiculo yaris = iniciales.get(0);
        Vehiculo ibiza  = iniciales.get(1);
        Vehiculo leon   = iniciales.get(2);
        Vehiculo model3 = iniciales.get(3);
        Vehiculo focus  = iniciales.get(5);
        // Historial de mantenimiento (se guarda en cascada con cada vehículo)
        yaris.addRevision(new Revision(LocalDate.of(2024, 3, 10), "Cambio de aceite y filtros", 120.0, 45000));
        yaris.addRevision(new Revision(LocalDate.of(2025, 2, 18), "Revisión oficial ITV", 55.0, 61200));

        ibiza.addRevision(new Revision(LocalDate.of(2024, 9, 5), "Pastillas de freno delanteras", 180.0, 72000));
        ibiza.addRevision(new Revision(LocalDate.of(2025, 6, 20), "Cambio de neumáticos", 340.0, null));

        leon.addRevision(new Revision(LocalDate.of(2025, 1, 14), "Cambio de embrague", 650.0, 88000));

        model3.addRevision(new Revision(LocalDate.of(2025, 4, 2), "Revisión de batería y software", 0.0, 30500));

        focus.addRevision(new Revision(LocalDate.of(2023, 11, 8), "Cambio de correa de distribución", 520.0, 120000));
        focus.addRevision(new Revision(LocalDate.of(2024, 10, 22), "Cambio de aceite", 95.0, 134000));
        focus.addRevision(new Revision(LocalDate.of(2025, 9, 30), "Sustitución de batería", 140.0, null));
        vehiculoRepository.saveAll(iniciales);

        log.info("Carga inicial completada: {} marcas y {} vehículos", 4, iniciales.size());
    }
}
