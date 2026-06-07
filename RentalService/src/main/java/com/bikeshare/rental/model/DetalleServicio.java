/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.model;

/**
 *
 * @author bnuevo
 */

public class DetalleServicio {

    private Integer idServicio;
    private Integer idAccesorio;
    private Integer cantidad;
    private Integer precioUnitario;

    public DetalleServicio() {}

    public DetalleServicio(Integer idServicio, Integer idAccesorio,
                            Integer cantidad, Integer precioUnitario) {
        this.idServicio      = idServicio;
        this.idAccesorio     = idAccesorio;
        this.cantidad        = cantidad;
        this.precioUnitario  = precioUnitario;
    }

    public Integer getIdServicio()                      { return idServicio; }
    public void setIdServicio(Integer id)               { this.idServicio = id; }

    public Integer getIdAccesorio()                     { return idAccesorio; }
    public void setIdAccesorio(Integer id)              { this.idAccesorio = id; }

    public Integer getCantidad()                        { return cantidad; }
    public void setCantidad(Integer c)                  { this.cantidad = c; }

    public Integer getPrecioUnitario()                  { return precioUnitario; }
    public void setPrecioUnitario(Integer p)            { this.precioUnitario = p; }
}
