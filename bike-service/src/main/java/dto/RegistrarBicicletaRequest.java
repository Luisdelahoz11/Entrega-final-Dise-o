/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

/**
 * ============================================================
 * RegistrarBicicletaRequest.java - DTO (Data Transfer Object)
 * ============================================================
 * Representa el JSON que nos llega cuando alguien hace
 * POST /bikes para registrar una bicicleta nueva.
 *
 * Ejemplo de JSON que llega:
 * {
 *   "color": "Roja",
 *   "modelo": "FX3",
 *   "tipo": "urbana",
 *   "idEstacion": 2,
 *   "direccionImagen": "uploads/bici_001.jpg",
 *   "creadoPor": 5
 * }
 * ============================================================
 */
public class RegistrarBicicletaRequest {

    private String  color;
    private String  modelo;
    private String  tipo;           // debe ser: montana | electrica | urbana
    private int     idEstacion;
    private String  direccionImagen; // puede ser null si no suben imagen
    private Integer creadoPor;       // id del usuario que hace el registro

    // Constructor vacío requerido por Gson para leer el JSON
    public RegistrarBicicletaRequest() {}

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getIdEstacion() { return idEstacion; }
    public void setIdEstacion(int idEstacion) { this.idEstacion = idEstacion; }

    public String getDireccionImagen() { return direccionImagen; }
    public void setDireccionImagen(String direccionImagen) { this.direccionImagen = direccionImagen; }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }
}
