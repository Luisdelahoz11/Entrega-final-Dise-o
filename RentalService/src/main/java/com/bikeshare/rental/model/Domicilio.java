/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.model;

/**
 *
 * @author bnuevo
 */

import java.time.LocalDateTime;

public class Domicilio {

    private Integer idDomicilio;
    private Integer idServicio;
    private String direccion;
    private LocalDateTime fechaEntrega;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Domicilio() {}

    public Integer getIdDomicilio()                         { return idDomicilio; }
    public void setIdDomicilio(Integer id)                  { this.idDomicilio = id; }

    public Integer getIdServicio()                          { return idServicio; }
    public void setIdServicio(Integer id)                   { this.idServicio = id; }

    public String getDireccion()                            { return direccion; }
    public void setDireccion(String d)                      { this.direccion = d; }

    public LocalDateTime getFechaEntrega()                  { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime f)            { this.fechaEntrega = f; }

    public String getEstado()                               { return estado; }
    public void setEstado(String estado)                    { this.estado = estado; }

    public LocalDateTime getFechaCreacion()                 { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)           { this.fechaCreacion = f; }

    public LocalDateTime getFechaActualizacion()            { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime f)      { this.fechaActualizacion = f; }
}