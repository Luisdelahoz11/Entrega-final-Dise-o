package warehouse.model;

/**
 * Modelo para el registro de cada pieza despachada al Taller del mecánico.
 * Mapeado de la tabla "part_orders".
 */
public class PartOrder {
    private long id;
    private long partId;
    private String partName; // Desnormalizado a través de JOINs de Base de Datos
    private String mechanicId;
    private String maintenanceId;
    private int quantity;
    private String status; // ENTREGADO | CONFIRMADO
    private String deliveredAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPartId() { return partId; }
    public void setPartId(long partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getMechanicId() { return mechanicId; }
    public void setMechanicId(String mechanicId) { this.mechanicId = mechanicId; }

    public String getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(String maintenanceId) { this.maintenanceId = maintenanceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(String deliveredAt) { this.deliveredAt = deliveredAt; }
}
