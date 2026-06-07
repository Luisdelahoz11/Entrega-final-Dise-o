/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.model;

/**
 *
 * @author bnuevo
 */

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Servicio {

    private Integer idServicio;
    private Integer idUsuarioCliente;
    private Integer idEmpleado;
    private Integer idBicicleta;
    private String tipoServicio;        // Alquiler, Domicilio
    private String descripcion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String estado;              // Activo, Cancelado, Finalizado, Retrasado
    private Integer idPrecioTarifa;
    private Integer idPromocion;
    private Integer idReserva;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Integer creadoPor;
    private Integer actualizadoPor;

    private List<DetalleServicio> accesorios = new ArrayList<>();
    private Domicilio domicilio;
    private Factura factura;

    public Servicio() {}

    public Integer getIdServicio()                          { return idServicio; }
    public void setIdServicio(Integer id)                   { this.idServicio = id; }

    public Integer getIdUsuarioCliente()                    { return idUsuarioCliente; }
    public void setIdUsuarioCliente(Integer id)             { this.idUsuarioCliente = id; }

    public Integer getIdEmpleado()                          { return idEmpleado; }
    public void setIdEmpleado(Integer id)                   { this.idEmpleado = id; }

    public Integer getIdBicicleta()                         { return idBicicleta; }
    public void setIdBicicleta(Integer id)                  { this.idBicicleta = id; }

    public String getTipoServicio()                         { return tipoServicio; }
    public void setTipoServicio(String tipo)                { this.tipoServicio = tipo; }

    public String getDescripcion()                          { return descripcion; }
    public void setDescripcion(String d)                    { this.descripcion = d; }

    public LocalDateTime getFechaInicio()                   { return fechaInicio; }
    public void setFechaInicio(LocalDateTime f)             { this.fechaInicio = f; }

    public LocalDateTime getFechaFin()                      { return fechaFin; }
    public void setFechaFin(LocalDateTime f)                { this.fechaFin = f; }

    public String getEstado()                               { return estado; }
    public void setEstado(String estado)                    { this.estado = estado; }

    public Integer getIdPrecioTarifa()                      { return idPrecioTarifa; }
    public void setIdPrecioTarifa(Integer id)               { this.idPrecioTarifa = id; }

    public Integer getIdPromocion()                         { return idPromocion; }
    public void setIdPromocion(Integer id)                  { this.idPromocion = id; }

    public Integer getIdReserva()                           { return idReserva; }
    public void setIdReserva(Integer id)                    { this.idReserva = id; }

    public LocalDateTime getFechaCreacion()                 { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)           { this.fechaCreacion = f; }

    public LocalDateTime getFechaActualizacion()            { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime f)      { this.fechaActualizacion = f; }

    public Integer getCreadoPor()                           { return creadoPor; }
    public void setCreadoPor(Integer id)                    { this.creadoPor = id; }

    public Integer getActualizadoPor()                      { return actualizadoPor; }
    public void setActualizadoPor(Integer id)               { this.actualizadoPor = id; }

    public List<DetalleServicio> getAccesorios()            { return accesorios; }
    public void setAccesorios(List<DetalleServicio> list)   { this.accesorios = list; }

    public Domicilio getDomicilio()                         { return domicilio; }
    public void setDomicilio(Domicilio d)                   { this.domicilio = d; }

    public Factura getFactura()                             { return factura; }
    public void setFactura(Factura f)                       { this.factura = f; }
}