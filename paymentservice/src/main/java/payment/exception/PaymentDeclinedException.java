package payment.exception;

/**
 * Se lanza cuando Wompi devuelve status = DECLINED o VOIDED para una transacción.
 * HTTP 422 Unprocessable Entity.
 */
public class PaymentDeclinedException extends ApiException {

    private final String wompiId;
    private final String reference;

    public PaymentDeclinedException(String wompiId, String reference) {
        super(422,
            "El pago fue rechazado por la pasarela de pagos (Referencia: " + reference
            + ", Wompi ID: " + wompiId + "). "
            + "Verifica los fondos de tu tarjeta, fecha de expiración o intenta con otro método de pago."
        );
        this.wompiId = wompiId;
        this.reference = reference;
    }

    public PaymentDeclinedException(String reference) {
        super(422,
            "El pago fue rechazado (Referencia: " + reference + "). "
            + "Verifica los datos de tu tarjeta o intenta con otro método de pago."
        );
        this.wompiId = null;
        this.reference = reference;
    }

    public String getWompiId() { return wompiId; }
    public String getReference() { return reference; }
}
