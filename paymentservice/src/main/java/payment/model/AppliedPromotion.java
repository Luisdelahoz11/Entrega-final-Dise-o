package payment.model;

/**
 * Registro de auditoría independiente para mapear qué transacciones usaron
 * qué cupones de descuento, cuánto se ahorró y cuándo sucedió.
 */
public class AppliedPromotion {
    private long id;
    private long promoId;
    private long transactionId;
    private String clientId;
    private double discountApplied;
    private long savedAmountCOP;
    private String appliedAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPromoId() { return promoId; }
    public void setPromoId(long promoId) { this.promoId = promoId; }

    public long getTransactionId() { return transactionId; }
    public void setTransactionId(long transactionId) { this.transactionId = transactionId; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public double getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(double discountApplied) { this.discountApplied = discountApplied; }

    public long getSavedAmountCOP() { return savedAmountCOP; }
    public void setSavedAmountCOP(long savedAmountCOP) { this.savedAmountCOP = savedAmountCOP; }

    public String getAppliedAt() { return appliedAt; }
    public void setAppliedAt(String appliedAt) { this.appliedAt = appliedAt; }
}
