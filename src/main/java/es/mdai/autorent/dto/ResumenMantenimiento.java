package es.mdai.autorent.dto;

/** Agregado del historial de mantenimiento de un vehículo, calculado en la base de datos. */
public record ResumenMantenimiento(Long numRevisiones, Double costeTotal) {
}