package es.mdai.autorent.dto;

import es.mdai.autorent.model.Marca;

public record MarcaDTO(Long id, String nombre, String paisOrigen, Integer anioFundacion) {

    public static MarcaDTO desde(Marca marca) {
        return new MarcaDTO(marca.getId(), marca.getNombre(),
                marca.getPaisOrigen(), marca.getAnioFundacion());
    }
}