package warehouse.model;

/**
 * Modelo para las Alertas por stock mínimo alcanzado. Mapeado de la tabla "stock_alerts".
 */
public class StockAlert {
    private long id;
    private long partId;
    private String partName; // Desnormalizado a través de JOINs de Base de Datos
    private int currentStock;
    private int minimumStock;
    private String status; // PENDIENTE | RESUELTA
    private String triggeredAt;
    private String resolvedAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPartId() { return partId; }
    public void setPartId(long partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }

    public int getMinimumStock() { return minimumStock; }
    public void setMinimumStock(int minimumStock) { this.minimumStock = minimumStock; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(String triggeredAt) { this.triggeredAt = triggeredAt; }

    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }
}
