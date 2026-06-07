/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * ============================================================
 * Mantenimiento.java - Model
 * ============================================================
 * Representa una fila de la tabla "mantenimiento" en la BD.
 *
 * Columnas de la tabla:
 *   id_mantenimiento  | id_bicicleta  | id_empleado
 *   fecha_inicio      | fecha_fin     | observaciones
 *   resultado         | fecha_creacion | fecha_actualizacion
 *   creado_por        | actualizado_por
 *
 * Valores del campo resultado (definidos por el equipo):
 *   'En proceso' | 'Finalizado' | 'Pendiente'
 * ============================================================
 */
public class Mantenimiento {

    private int       idMantenimiento;
    private int       idBicicleta;
    private int       idEmpleado;
    private Date      fechaInicio;
    private Date      fechaFin;          // null mientras esté en proceso
    private String    observaciones;
    private String    resultado;         // En proceso | Finalizado | Pendiente
    private Timestamp fechaCreacion;
    private Timestamp fechaActualizacion;
    private Integer   creadoPor;
    private Integer   actualizadoPor;

    public Mantenimiento() {}

    public Mantenimiento(int idMantenimiento, int idBicicleta, int idEmpleado,
                         Date fechaInicio, Date fechaFin, String observaciones,
                         String resultado, Timestamp fechaCreacion,
                         Timestamp fechaActualizacion, Integer creadoPor,
                         Integer actualizadoPor) {
        this.idMantenimiento    = idMantenimiento;
        this.idBicicleta        = idBicicleta;
        this.idEmpleado         = idEmpleado;
        this.fechaInicio        = fechaInicio;
        this.fechaFin           = fechaFin;
        this.observaciones      = observaciones;
        this.resultado          = resultado;
        this.fechaCreacion      = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.creadoPor          = creadoPor;
        this.actualizadoPor     = actualizadoPor;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int getIdMantenimiento() { return idMantenimiento; }
    public void setIdMantenimiento(int idMantenimiento) { this.idMantenimiento = idMantenimiento; }

    public int getIdBicicleta() { return idBicicleta; }
    public void setIdBicicleta(int idBicicleta) { this.idBicicleta = idBicicleta; }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public Date getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }

    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }

    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) { this.actualizadoPor = actualizadoPor; }
}