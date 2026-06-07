package com.bikeshare.station.model;

public class StationRequestDTO {
    private String nombre;
    private String descripcion;
    private String direccion;
    private String ciudad;
    private double latitud;
    private double longitud;
    private int capacidadmaxima;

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
}