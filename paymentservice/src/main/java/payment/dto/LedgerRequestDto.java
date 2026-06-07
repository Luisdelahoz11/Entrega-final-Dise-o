package payment.dto;

/**
 * DTO para registrar un movimiento manual en el libro mayor (POST /api/payments/finance/ledger)
 */
public class LedgerRequestDto {
    private String type;         // INGRESO | EGRESO
    private String reference;
    private long amountCOP;
    private String description;
    private String ownerId;

    // Getters y Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public long getAmountCOP() { return amountCOP; }
    public void setAmountCOP(long amountCOP) { this.amountCOP = amountCOP; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
}
