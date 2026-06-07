package com.bikeshare.reservation.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Reservation {

    private Integer idReserva;
    private Integer idUsuarioCliente;
    private Integer idBicicleta;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String estado;          // Activa, Cancelada, Completada, Convertida
    private String descripcionCancelacion;
    private Integer idEmpleadoCancela;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Integer creadoPor;
    private Integer actualizadoPor;
    private List<ReservationAccessory> accesorios = new ArrayList<>();

    public Reservation() {}

    public Integer getIdReserva()                          { return idReserva; }
    public void setIdReserva(Integer id)                   { this.idReserva = id; }

    public Integer getIdUsuarioCliente()                   { return idUsuarioCliente; }
    public void setIdUsuarioCliente(Integer id)            { this.idUsuarioCliente = id; }

    public Integer getIdBicicleta()                        { return idBicicleta; }
    public void setIdBicicleta(Integer id)                 { this.idBicicleta = id; }

    public LocalDateTime getFechaInicio()                  { return fechaInicio; }
    public void setFechaInicio(LocalDateTime f)            { this.fechaInicio = f; }

    public LocalDateTime getFechaFin()                     { return fechaFin; }
    public void setFechaFin(LocalDateTime f)               { this.fechaFin = f; }

    public String getEstado()                              { return estado; }
    public void setEstado(String estado)                   { this.estado = estado; }

    public String getDescripcionCancelacion()              { return descripcionCancelacion; }
    public void setDescripcionCancelacion(String d)        { this.descripcionCancelacion = d; }

    public Integer getIdEmpleadoCancela()                  { return idEmpleadoCancela; }
    public void setIdEmpleadoCancela(Integer id)           { this.idEmpleadoCancela = id; }

    public LocalDateTime getFechaCreacion()                { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)          { this.fechaCreacion = f; }

    public LocalDateTime getFechaActualizacion()           { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime f)     { this.fechaActualizacion = f; }

    public Integer getCreadoPor()                          { return creadoPor; }
    public void setCreadoPor(Integer id)                   { this.creadoPor = id; }

    public Integer getActualizadoPor()                     { return actualizadoPor; }
    public void setActualizadoPor(Integer id)              { this.actualizadoPor = id; }

    public List<ReservationAccessory> getAccesorios()              { return accesorios; }
    public void setAccesorios(List<ReservationAccessory> list)     { this.accesorios = list; }
}