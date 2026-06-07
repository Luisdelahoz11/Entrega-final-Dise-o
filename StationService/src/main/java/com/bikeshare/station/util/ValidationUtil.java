package com.bikeshare.station.util;

import com.bikeshare.station.model.StationRequestDTO;

public class ValidationUtil {

    public static void validateStation(StationRequestDTO dto) {
        if (dto.getNombre() == null || dto.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre es obligatorio");
        if (dto.getDireccion() == null || dto.getDireccion().isBlank())
            throw new IllegalArgumentException("La dirección es obligatoria");
        if (dto.getCiudad() == null || dto.getCiudad().isBlank())
            throw new IllegalArgumentException("La ciudad es obligatoria");
        if (dto.getLatitud() < -90 || dto.getLatitud() > 90)
            throw new IllegalArgumentException("Latitud inválida");
        if (dto.getLongitud() < -180 || dto.getLongitud() > 180)
            throw new IllegalArgumentException("Longitud inválida");
        if (dto.getCapacidadmaxima() <= 0)
            throw new IllegalArgumentException("La capacidad debe ser mayor a 0");
    }
}