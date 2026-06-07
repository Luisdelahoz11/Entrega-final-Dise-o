/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;

/**
 * ================================================================
 * Estacion.java  –  Model
 * ================================================================
 * Representa una fila de la tabla "estacion".
 * Las bicicletas están asignadas a una estación.
 *
 * Columnas de la tabla:
 *   id_estacion, capacidadmaxima, direccion, estado,
 *   fecha_creacion, fecha_actualizacion, creado_por, actualizado_por
 *
 * Nota: en la BD el campo es "capacidadmaxima" (sin mayúscula),
 * por eso lo mapeamos así en el Repository.
 * ================================================================
 */
public class Estacion {

    private int       idEstacion;
    private int       capacidadMaxima;
    private String    direccion;
    private String    estado;
    private Timestamp fechaCreacion;
    private Timestamp fechaActualizacion;
    private Integer   creadoPor;
    private Integer   actualizadoPor;

    // Constructor vacío — requerido por Gson
    public Estacion() {}

    // ── Getters y Setters ─────────────────────────────────────────

    public int getIdEstacion() { return idEstacion; }
    public void setIdEstacion(int idEstacion) { this.idEstacion = idEstacion; }

    public int getCapacidadMaxima() { return capacidadMaxima; }
    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }

    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) {
        this.actualizadoPor = actualizadoPor;
    }
}
