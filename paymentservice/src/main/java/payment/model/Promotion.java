package payment.model;

/**
 * Modelo para las Promociones y cupones de descuento activos.
 * Mapeado directo a la tabla "promotions".
 */
public class Promotion {
    private long id;
    private String code;
    private String description;
    private double discount;       // Fracción: 0.15 = 15% de descuento
    private long minAmount;      // Monto mínimo en COP
    private int minRentals;     // Número mínimo de alquileres anteriores requeridos
    private String validFrom;      // Timestamp ISO o nulo
    private String validUntil;     // Timestamp ISO o nulo
    private boolean active;        // Soft-delete

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public long getMinAmount() { return minAmount; }
    public void setMinAmount(long minAmount) { this.minAmount = minAmount; }

    public int getMinRentals() { return minRentals; }
    public void setMinRentals(int minRentals) { this.minRentals = minRentals; }

    public String getValidFrom() { return validFrom; }
    public void setValidFrom(String validFrom) { this.validFrom = validFrom; }

    public String getValidUntil() { return validUntil; }
    public void setValidUntil(String validUntil) { this.validUntil = validUntil; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
