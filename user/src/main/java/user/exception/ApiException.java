package user.exception;

/**
 * Excepción personalizada para manejar códigos HTTP y errores de validación.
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
