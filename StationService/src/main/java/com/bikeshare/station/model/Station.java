package com.bikeshare.station.model;

import java.time.LocalDateTime;

public class Station {
    private Integer idEstacion;
    private String nombre;
    private String descripcion;
    private String direccion;
    private String ciudad;
    private double latitud;
    private double longitud;
    private int capacidadmaxima;
    private int slotsDisponibles;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Integer creadoPor;
    private Integer actualizadoPor;

    public Station() {}

    public Integer getIdEstacion() { return idEstacion; }
    public void setIdEstacion(Integer idEstacion) { this.idEstacion = idEstacion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public int getCapacidadmaxima() { return capacidadmaxima; }
    public void setCapacidadmaxima(int capacidadmaxima) { this.capacidadmaxima = capacidadmaxima; }

    public int getSlotsDisponibles() { return slotsDisponibles; }
    public void setSlotsDisponibles(int slotsDisponibles) { this.slotsDisponibles = slotsDisponibles; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }

    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) { this.actualizadoPor = actualizadoPor; }
}