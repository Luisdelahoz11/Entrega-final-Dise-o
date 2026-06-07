package warehouse.dto;

import warehouse.model.StockAlert;

/**
 * DTO para la respuesta JSON de una alerta de stock.
 * Calcula de manera desnormalizada e interactiva el deficit necesario para alcanzar el stock mínimo.
 */
public class StockAlertResponseDto {
    private long id;
    private long partId;
    private String partName;
    private int currentStock;
    private int minimumStock;
    private int deficit; // Campo calculado en tiempo de transporte: minimumStock - currentStock
    private String status;
    private String triggeredAt;
    private String resolvedAt;

    public static StockAlertResponseDto from(StockAlert alert) {
        StockAlertResponseDto dto = new StockAlertResponseDto();
        dto.setId(alert.getId());
        dto.setPartId(alert.getPartId());
        dto.setPartName(alert.getPartName());
        dto.setCurrentStock(alert.getCurrentStock());
        dto.setMinimumStock(alert.getMinimumStock());
        dto.setDeficit(Math.max(0, alert.getMinimumStock() - alert.getCurrentStock()));
        dto.setStatus(alert.getStatus());
        dto.setTriggeredAt(alert.getTriggeredAt());
        dto.setResolvedAt(alert.getResolvedAt());
        return dto;
    }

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

    public int getDeficit() { return deficit; }
    public void setDeficit(int deficit) { this.deficit = deficit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(String triggeredAt) { this.triggeredAt = triggeredAt; }

    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }
}
