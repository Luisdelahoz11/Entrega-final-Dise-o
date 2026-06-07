package payment.model;

/**
 * Modelo para las Transacciones financieras de cobro en Wompi.
 * Mapeado directo a la tabla "transactions".
 */
public class Transaction {
    private long id;
    private String wompiId;
    private String reference;
    private String clientId;
    private String clientEmail;
    private long amountCOP;
    private String status;         // APPROVED, PENDING, DECLINED, VOIDED
    private String paymentMethod;  // CARD, NEQUI, PSE, etc.
    private String promoApplied;   // Código de promoción, opcional
    private String createdAt;
    private String updatedAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getWompiId() { return wompiId; }
    public void setWompiId(String wompiId) { this.wompiId = wompiId; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

    public long getAmountCOP() { return amountCOP; }
    public void setAmountCOP(long amountCOP) { this.amountCOP = amountCOP; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPromoApplied() { return promoApplied; }
    public void setPromoApplied(String promoApplied) { this.promoApplied = promoApplied; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
