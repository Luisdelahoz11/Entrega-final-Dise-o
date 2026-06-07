package payment.dto;

/**
 * DTO para la petición de creación o edición de promociones (POST /api/payments/promotions)
 */
public class PromotionRequestDto {
    private String code;
    private String description;
    private double discount;
    private long minAmount;
    private int minRentals;
    private String validFrom;
    private String validUntil;

    // Getters y Setters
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
}
