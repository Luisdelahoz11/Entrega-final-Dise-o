/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;
/**
 * ================================================================
 * BicicletaResponse.java  –  DTO
 * ================================================================
 * Es el objeto que se convierte a JSON y se devuelve al cliente
 * en los endpoints GET de bicicletas.
 *
 * Incluye los datos de la estación gracias al JOIN que hace
 * el Repository, así el cliente no necesita hacer una segunda
 * llamada para saber en qué estación está la bici.
 *
 * Ejemplo del JSON que se devuelve:
 * {
 *   "idBicicleta": 1,
 *   "color": "rojo",
 *   "modelo": "GW MTB 29",
 *   "tipo": "montana",
 *   "estadoOperativo": "Disponible",
 *   "estadoVinculativo": "Aceptada",
 *   "direccionImagen": null,
 *   "idEstacion": 1,
 *   "direccionEstacion": "Calle 72 #45-12",
 *   "estadoEstacion": "Activa",
 *   "capacidadMaximaEstacion": 10
 * }
 * ================================================================
 */
public class BicicletaResponse {

    private int     idBicicleta;
    private String  color;
    private String  modelo;
    private String  tipo;
    private String  estadoOperativo;
    private String  estadoVinculativo;
    private String  direccionImagen;

    // Datos de la estación (del JOIN en el Repository)
    private int     idEstacion;
    private String  direccionEstacion;
    private String  estadoEstacion;
    private int     capacidadMaximaEstacion;
    private Integer creadoPor; 

    public BicicletaResponse() {}

    // ── Getters y Setters ─────────────────────────────────────────

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }
    
    public int getIdBicicleta() { return idBicicleta; }
    public void setIdBicicleta(int idBicicleta) { this.idBicicleta = idBicicleta; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEstadoOperativo() { return estadoOperativo; }
    public void setEstadoOperativo(String estadoOperativo) {
        this.estadoOperativo = estadoOperativo;
    }

    public String getEstadoVinculativo() { return estadoVinculativo; }
    public void setEstadoVinculativo(String estadoVinculativo) {
        this.estadoVinculativo = estadoVinculativo;
    }

    public String getDireccionImagen() { return direccionImagen; }
    public void setDireccionImagen(String direccionImagen) {
        this.direccionImagen = direccionImagen;
    }

    public int getIdEstacion() { return idEstacion; }
    public void setIdEstacion(int idEstacion) { this.idEstacion = idEstacion; }

    public String getDireccionEstacion() { return direccionEstacion; }
    public void setDireccionEstacion(String direccionEstacion) {
        this.direccionEstacion = direccionEstacion;
    }

    public String getEstadoEstacion() { return estadoEstacion; }
    public void setEstadoEstacion(String estadoEstacion) {
        this.estadoEstacion = estadoEstacion;
    }

    public int getCapacidadMaximaEstacion() { return capacidadMaximaEstacion; }
    public void setCapacidadMaximaEstacion(int capacidadMaximaEstacion) {
        this.capacidadMaximaEstacion = capacidadMaximaEstacion;
    }
}
