package payment.exception;

/**
 * Se lanza cuando no existe o ha expirado una promoción consultada.
 * HTTP 404 Not Found.
 */
public class PromotionNotFoundException extends ApiException {

    public PromotionNotFoundException(long id) {
        super(404, "No existe ninguna campaña de promoción registrada con el ID: " + id);
    }

    public PromotionNotFoundException(String code) {
        super(404, "No se encontró ninguna promoción activa o aplicable con el código de cupón: '" + code + "'");
    }
}
