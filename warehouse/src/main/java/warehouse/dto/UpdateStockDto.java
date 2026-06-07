package warehouse.dto;

/**
 * DTO para la petición de actualizar manualmente el stock de una pieza.
 */
public class UpdateStockDto {
    private int newQuantity;
    private String reason;

    // Getters y Setters
    public int getNewQuantity() { return newQuantity; }
    public void setNewQuantity(int newQuantity) { this.newQuantity = newQuantity; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
