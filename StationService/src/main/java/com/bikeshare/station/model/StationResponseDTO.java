package com.bikeshare.station.model;

import java.time.LocalDateTime;

public class StationResponseDTO {
    private Integer idEstacion;
    private String nombre;
    private String descripcion;
    private String direccion;
    private String ciudad;
    private double latitud;
    private double longitud;
    private int totalSlots;
    private int slotsDisponibles;
    private int slotsOcupados;
    private double porcentajeOcupacion;
    private String estado;
    private LocalDateTime fechaCreacion;

    public static StationResponseDTO from(Station s) {
        StationResponseDTO dto = new StationResponseDTO();
        dto.idEstacion        = s.getIdEstacion();
        dto.nombre            = s.getNombre();
        dto.descripcion       = s.getDescripcion();
        dto.direccion         = s.getDireccion();
        dto.ciudad            = s.getCiudad();
        dto.latitud           = s.getLatitud();
        dto.longitud          = s.getLongitud();
        dto.totalSlots        = s.getCapacidadmaxima();
        dto.slotsDisponibles  = s.getSlotsDisponibles();
        dto.slotsOcupados     = s.getCapacidadmaxima() - s.getSlotsDisponibles();
        dto.porcentajeOcupacion = s.getCapacidadmaxima() > 0
            ? Math.round(((double) dto.slotsOcupados / s.getCapacidadmaxima()) * 100.0 * 10.0) / 10.0
            : 0;
        dto.estado            = s.getEstado();
        dto.fechaCreacion     = s.getFechaCreacion();
        return dto;
    }

    public Integer getIdEstacion() { return idEstacion; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public int getTotalSlots() { return totalSlots; }
    public int getSlotsDisponibles() { return slotsDisponibles; }
    public int getSlotsOcupados() { return slotsOcupados; }
    public double getPorcentajeOcupacion() { return porcentajeOcupacion; }
    public String getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}