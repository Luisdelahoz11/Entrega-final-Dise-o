package warehouse.dto;

import warehouse.model.Part;

/**
 * DTO para la representación del repuesto que se devuelve en las respuestas JSON.
 * Incluye lógica de negocio para derivar stockStatus de forma dinámica.
 */
public class PartResponseDto {
    private long id;
    private String name;
    private String code;
    private String category;
    private String description;
    private int currentStock;
    private int minimumStock;
    private String unit;
    private double unitPrice;
    private String stockStatus; // "OK" | "BAJO" | "CRITICO"

    public static PartResponseDto from(Part part) {
        PartResponseDto dto = new PartResponseDto();
        dto.setId(part.getId());
        dto.setName(part.getName());
        dto.setCode(part.getCode());
        dto.setCategory(part.getCategory());
        dto.setDescription(part.getDescription());
        dto.setCurrentStock(part.getCurrentStock());
        dto.setMinimumStock(part.getMinimumStock());
        dto.setUnit(part.getUnit());
        dto.setUnitPrice(part.getUnitPrice());

        // Derivar el estado del stock
        if (part.getCurrentStock() == 0) {
            dto.setStockStatus("CRITICO");
        } else if (part.getCurrentStock() <= part.getMinimumStock()) {
            dto.setStockStatus("BAJO");
        } else {
            dto.setStockStatus("OK");
        }
        return dto;
    }

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }

    public int getMinimumStock() { return minimumStock; }
    public void setMinimumStock(int minimumStock) { this.minimumStock = minimumStock; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public String getStockStatus() { return stockStatus; }
    public void setStockStatus(String stockStatus) { this.stockStatus = stockStatus; }
}
