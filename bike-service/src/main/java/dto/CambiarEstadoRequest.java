/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;
/**
 * ============================================================
 * CambiarEstadoRequest.java - DTO
 * ============================================================
 * JSON que llega en los endpoints PATCH para cambiar estados.
 *
 * Se usa para dos rutas:
 *   PATCH /bikes/{id}/status     → cambia estado_operativo
 *   PATCH /bikes/{id}/vinculativo → cambia estado_vinculativo
 *
 * Ejemplo de JSON para cambiar estado operativo:
 * {
 *   "nuevoEstado": "En mantenimiento",
 *   "actualizadoPor": 3
 * }
 *
 * Ejemplo para cambiar estado vinculativo:
 * {
 *   "nuevoEstado": "Aceptada",
 *   "actualizadoPor": 1
 * }
 * ============================================================
 */
public class CambiarEstadoRequest {

    private String  nuevoEstado;    // El nuevo valor del estado
    private Integer actualizadoPor; // ID del usuario que hace el cambio (puede ser null)

    public CambiarEstadoRequest() {}

    public String getNuevoEstado() { return nuevoEstado; }
    public void setNuevoEstado(String nuevoEstado) { this.nuevoEstado = nuevoEstado; }

    public Integer getActualizadoPor() { return actualizadoPor; }
    public void setActualizadoPor(Integer actualizadoPor) { this.actualizadoPor = actualizadoPor; }
}
