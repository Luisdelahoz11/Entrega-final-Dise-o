/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;

/**
 * ============================================================
 * Novedad.java - Model
 * ============================================================
 * Representa una fila de la tabla "novedad" en la BD.
 *
 * Las novedades las crean mecánicos y clientes para reportar
 * inconvenientes (daños, situaciones inesperadas, etc.).
 *
 * Columnas:
 *   id_novedad  | id_usuario | tipo_usuario | titulo
 *   descripcion | estado     | fecha_creacion | fecha_actualizacion
 *   creado_por  | actualizado_por
 *
 * Estado: 'Abierta' | 'Cerrada'
 * tipo_usuario: 'mecanico' | 'cliente'
 * ============================================================
 */
public class Novedad {

    private int       idNovedad;
    private int       idUsuario;
    private String    tipoUsuario;    // mecanico | cliente
    private String    titulo;
    private String    descripcion;
    private String    estado;         // Abierta | Cerrada
    private Timestamp fechaCreacion;
    private Timestamp fechaActualizacion;
    private Integer   creadoPor;
    private Integer   actualizadoPor;

    public Novedad() {}

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int getIdNovedad() { return idNovedad; }
    public void setIdNovedad(int idNovedad) { this.idNovedad = idNovedad; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }

    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) { this.actualizadoPor = actualizadoPor; }
}