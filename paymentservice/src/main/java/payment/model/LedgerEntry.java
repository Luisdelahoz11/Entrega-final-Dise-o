package payment.model;

/**
 * Representación de un movimiento contable registrado en el libro mayor.
 * 'INGRESO' = Entrada de efectivo por cobros de alquiler.
 * 'EGRESO' = Salida por pago de mantenimiento u otros conceptos.
 */
public class LedgerEntry {
    private long id;
    private String type;         // INGRESO o EGRESO
    private String reference;    // Referencia de la operación externa (ej. rnt_123, mnt_456)
    private long amountCOP;      // Valor del movimiento contable (siempre positivo)
    private String description;
    private String clientId;     // ID del usuario de la app, opcional
    private String ownerId;      // ID del arrendador dueño de la bicicleta, opcional
    private String createdAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public long getAmountCOP() { return amountCOP; }
    public void setAmountCOP(long amountCOP) { this.amountCOP = amountCOP; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
