/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;
 
/**
 * ============================================================
 * Bicicleta.java - Model
 * ============================================================
 * Representa una fila de la tabla "bicicleta" en la base de datos.
 * Cada atributo corresponde a una columna de esa tabla.
 *
 * Valores permitidos por los CHECK de la BD:
 *
 *   tipo:
 *     'montana' | 'electrica' | 'urbana'
 *
 *   estado_operativo:
 *     'Disponible' | 'Ocupada' | 'En mantenimiento' | 'Retirada'
 *
 *   estado_vinculativo:
 *     'Pendiente' | 'Aceptada' | 'Rechazada' | 'no vinculado'
 * ============================================================
 */
public class Bicicleta {
 
    private int       idBicicleta;
    private String    color;
    private String    modelo;
    private String    tipo;               // montana | electrica | urbana
    private String    estadoVinculativo;  // Pendiente | Aceptada | Rechazada | no vinculado
    private String    estadoOperativo;    // Disponible | Ocupada | En mantenimiento | Retirada
    private int       idEstacion;
    private String    direccionImagen;
    private Timestamp fechaCreacion;
    private Timestamp fechaActualizacion;
    private Integer   creadoPor;
    private Integer   actualizadoPor;
 
    // Constructor vacío (necesario para Gson y para crear objetos en blanco)
    public Bicicleta() {}
 
    // Constructor completo (útil cuando queremos crear una bici con todos los datos)
    public Bicicleta(int idBicicleta, String color, String modelo, String tipo,
                     String estadoVinculativo, String estadoOperativo, int idEstacion,
                     String direccionImagen, Timestamp fechaCreacion,
                     Timestamp fechaActualizacion, Integer creadoPor, Integer actualizadoPor) {
        this.idBicicleta        = idBicicleta;
        this.color              = color;
        this.modelo             = modelo;
        this.tipo               = tipo;
        this.estadoVinculativo  = estadoVinculativo;
        this.estadoOperativo    = estadoOperativo;
        this.idEstacion         = idEstacion;
        this.direccionImagen    = direccionImagen;
        this.fechaCreacion      = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.creadoPor          = creadoPor;
        this.actualizadoPor     = actualizadoPor;
    }
 
    // ── Getters y Setters ─────────────────────────────────────────────────────
 
    public int getIdBicicleta() { return idBicicleta; }
    public void setIdBicicleta(int idBicicleta) { this.idBicicleta = idBicicleta; }
 
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
 
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
 
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
 
    public String getEstadoVinculativo() { return estadoVinculativo; }
    public void setEstadoVinculativo(String estadoVinculativo) { this.estadoVinculativo = estadoVinculativo; }
 
    public String getEstadoOperativo() { return estadoOperativo; }
    public void setEstadoOperativo(String estadoOperativo) { this.estadoOperativo = estadoOperativo; }
 
    public int getIdEstacion() { return idEstacion; }
    public void setIdEstacion(int idEstacion) { this.idEstacion = idEstacion; }
 
    public String getDireccionImagen() { return direccionImagen; }
    public void setDireccionImagen(String direccionImagen) { this.direccionImagen = direccionImagen; }
 
    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }
 
    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
 
    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }
 
    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) { this.actualizadoPor = actualizadoPor; }
}
