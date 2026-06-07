/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

/**
 * ============================================================
 * ServiceException.java - Maintenance Service
 * ============================================================
 * Excepción personalizada para errores de lógica de negocio.
 *
 * Códigos HTTP más usados:
 *   400 → Bad Request  (datos mal enviados)
 *   404 → Not Found    (recurso no existe)
 *   409 → Conflict     (viola una regla de negocio)
 *   500 → Server Error (fallo interno)
 * ============================================================
 */
public class ServiceException extends Exception {

    private final int codigoHttp;

    public ServiceException(String mensaje, int codigoHttp) {
        super(mensaje);
        this.codigoHttp = codigoHttp;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }
}