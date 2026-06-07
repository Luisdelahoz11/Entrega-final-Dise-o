package warehouse.exception;

/**
 * Excepción cuando un repuesto requerido no existe.
 */
public class PartNotFoundException extends ApiException {
    public PartNotFoundException(long id) {
        super(404, "Repuesto con ID " + id + " no encontrado en el inventario.");
    }
}
