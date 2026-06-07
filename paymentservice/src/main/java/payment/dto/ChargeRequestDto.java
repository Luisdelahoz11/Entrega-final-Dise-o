package payment.dto;

/**
 * DTO para la petición de cobro (POST /api/payments/charge)
 */
public class ChargeRequestDto {
    private String cardToken;
    private String clientEmail;
    private String clientId;
    private long montoCOP;
    private String referencia;

    // Getters y Setters
    public String getCardToken() { return cardToken; }
    public void setCardToken(String cardToken) { this.cardToken = cardToken; }

    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public long getMontoCOP() { return montoCOP; }
    public void setMontoCOP(long montoCOP) { this.montoCOP = montoCOP; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
}
