package warehouse.exception;

/**
 * Excepción lanzada cuando la cantidad solicitada de repuestos supera las existencias físicas.
 */
public class InsufficientStockException extends ApiException {
    public InsufficientStockException(String partName, int available) {
        super(409, "Stock insuficiente para el repuesto '" + partName + "'. Unidades físicas disponibles: " + available);
    }
}
