/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package exception;

/**
 * ============================================================
 * ServiceException.java
 * ============================================================
 * Excepción personalizada para errores de lógica de negocio.
 *
 * Cuando una regla del sistema no se cumple, en lugar de dejar
 * que el error se propague sin control, lanzamos esta excepción
 * con un mensaje claro y el código HTTP que corresponde.
 *
 * * Códigos más usados:
 *   400 → Bad Request  (datos mal enviados por el cliente)
 *   404 → Not Found    (el recurso no existe)
 *   409 → Conflict     (la operación viola una regla de negocio)
 *   500 → Server Error (fallo interno inesperado)
 * 
 * Ejemplos de uso:
 *   throw new ServiceException("El tipo de bicicleta no es válido", 400);
 *   throw new ServiceException("Bicicleta no encontrada", 404);
 *   throw new ServiceException("No se puede retirar una bici ocupada", 409);
 *
 * El Servlet la captura y devuelve el mensaje como JSON al cliente.
 * ============================================================
 */
public class ServiceException extends Exception {

    // El código HTTP que se va a devolver al cliente
    // 400 = Bad Request (datos mal enviados)
    // 404 = Not Found (no existe)
    // 409 = Conflict (la operación viola una regla)
    // 500 = Internal Server Error (algo falló internamente)
    private final int codigoHttp;

    public ServiceException(String mensaje, int codigoHttp) {
        super(mensaje);
        this.codigoHttp = codigoHttp;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }
}
