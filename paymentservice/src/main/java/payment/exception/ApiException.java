package payment.exception;

/**
 * Excepción base del Payment Service.
 * Todas las excepciones de dominio la extienden para que los controladores
 * puedan atraparlas con un solo catch y devolver el código HTTP oportuno con un JSON de error.
 */
public class ApiException extends RuntimeException {

    private final int httpStatus;

    public ApiException(int httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public ApiException(int httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
