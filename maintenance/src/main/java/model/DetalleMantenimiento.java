/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class DetalleMantenimiento {

    private int idDetalleMantenimiento;
    private int idMantenimiento;
    private int idRepuesto;
    private String descripcion;
    private int cantidad;

    public DetalleMantenimiento() {
    }

    public DetalleMantenimiento(int idDetalleMantenimiento,
                                int idMantenimiento,
                                int idRepuesto,
                                String descripcion,
                                int cantidad) {
        this.idDetalleMantenimiento = idDetalleMantenimiento;
        this.idMantenimiento = idMantenimiento;
        this.idRepuesto = idRepuesto;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
    }

    public int getIdDetalleMantenimiento() {
        return idDetalleMantenimiento;
    }

    public void setIdDetalleMantenimiento(int idDetalleMantenimiento) {
        this.idDetalleMantenimiento = idDetalleMantenimiento;
    }

    public int getIdMantenimiento() {
        return idMantenimiento;
    }

    public void setIdMantenimiento(int idMantenimiento) {
        this.idMantenimiento = idMantenimiento;
    }

    public int getIdRepuesto() {
        return idRepuesto;
    }

    public void setIdRepuesto(int idRepuesto) {
        this.idRepuesto = idRepuesto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}