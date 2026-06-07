package warehouse.dto;

/**
 * DTO para registrar la entrega física de un repuesto a un mecánico en el taller.
 */
public class OrderDeliveryDto {
    private long partId;
    private String mechanicId;
    private String maintenanceId;
    private int quantity;

    // Getters y Setters
    public long getPartId() { return partId; }
    public void setPartId(long partId) { this.partId = partId; }

    public String getMechanicId() { return mechanicId; }
    public void setMechanicId(String mechanicId) { this.mechanicId = mechanicId; }

    public String getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(String maintenanceId) { this.maintenanceId = maintenanceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
