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

public class Factura {

    private Integer idFactura;
    private Integer idServicio;
    private LocalDateTime fechaEmision;
    private String metodoPago;
    private Integer idPromocion;
    private BigDecimal total;
    private String estado;
    private LocalDateTime fechaCreacion;

    public Factura() {}

    public Integer getIdFactura()                       { return idFactura; }
    public void setIdFactura(Integer id)                { this.idFactura = id; }

    public Integer getIdServicio()                      { return idServicio; }
    public void setIdServicio(Integer id)               { this.idServicio = id; }

    public LocalDateTime getFechaEmision()              { return fechaEmision; }
    public void setFechaEmision(LocalDateTime f)        { this.fechaEmision = f; }

    public String getMetodoPago()                       { return metodoPago; }
    public void setMetodoPago(String m)                 { this.metodoPago = m; }

    public Integer getIdPromocion()                     { return idPromocion; }
    public void setIdPromocion(Integer id)              { this.idPromocion = id; }

    public BigDecimal getTotal()                        { return total; }
    public void setTotal(BigDecimal total)              { this.total = total; }

    public String getEstado()                           { return estado; }
    public void setEstado(String estado)                { this.estado = estado; }

    public LocalDateTime getFechaCreacion()             { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)       { this.fechaCreacion = f; }
}
