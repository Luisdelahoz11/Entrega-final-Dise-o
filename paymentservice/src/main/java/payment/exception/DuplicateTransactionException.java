package payment.exception;

/**
 * Se lanza cuando se intenta cobrar una referencia que ya fue pagada satisfactoriamente.
 * HTTP 409 Conflict: previene la duplicidad de cobros.
 */
public class DuplicateTransactionException extends ApiException {

    private final String reference;

    public DuplicateTransactionException(String reference) {
        super(409,
            "Ya existe un pago aprobado en el sistema para la referencia '" + reference + "'. "
            + "No se procesará un cobro duplicado para evitar cobros redundantes."
        );
        this.reference = reference;
    }

    public String getReference() { return reference; }
}
