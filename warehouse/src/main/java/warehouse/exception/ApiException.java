package warehouse.exception;

/**
 * Excepción base para el servicio de Warehouse. Permite que los Servlets capturen
 * excepciones de negocio con un solo bloque catch y respondan con el código HTTP adecuado.
 */
public class ApiException extends RuntimeException {
    private final int httpStatus;

    public ApiException(int httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
