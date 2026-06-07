package com.bikeshare.reservation.model;

import java.time.LocalDateTime;

public class ReservationAccessory {

    private Integer idReservaAccesorio;
    private Integer idReserva;
    private String nombreAccesorio;
    private Integer cantidad;
    private LocalDateTime fechaCreacion;

    public ReservationAccessory() {}

    public ReservationAccessory(Integer idReserva, String nombreAccesorio, Integer cantidad) {
        this.idReserva       = idReserva;
        this.nombreAccesorio = nombreAccesorio;
        this.cantidad        = cantidad;
    }

    public Integer getIdReservaAccesorio()                  { return idReservaAccesorio; }
    public void setIdReservaAccesorio(Integer id)           { this.idReservaAccesorio = id; }

    public Integer getIdReserva()                           { return idReserva; }
    public void setIdReserva(Integer id)                    { this.idReserva = id; }

    public String getNombreAccesorio()                      { return nombreAccesorio; }
    public void setNombreAccesorio(String nombre)           { this.nombreAccesorio = nombre; }

    public Integer getCantidad()                            { return cantidad; }
    public void setCantidad(Integer cantidad)               { this.cantidad = cantidad; }

    public LocalDateTime getFechaCreacion()                 { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)           { this.fechaCreacion = f; }
}