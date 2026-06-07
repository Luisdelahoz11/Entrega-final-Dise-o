package delivery.dto;

import delivery.model.Delivery;

/**
 * DTO de respuesta estándar para entregas.
 * Encapsula la entidad Delivery para el contrato de la API.
 */
public class DeliveryResponseDto {
    private String delivery_id;
    private String status;
    private Delivery.RiderInfo rider;
    private Delivery.ClientInfo client;
    private String bike_id;
    private Delivery.Destination destination;
    private String estimated_arrival;
    private String updated_at;
    private String created_at;

    public DeliveryResponseDto() {}

    public static DeliveryResponseDto from(Delivery d) {
        DeliveryResponseDto dto = new DeliveryResponseDto();
        dto.delivery_id = d.getDelivery_id();
        dto.status = d.getStatus();
        dto.rider = d.getRider();
        dto.client = d.getClient();
        dto.bike_id = d.getBike_id();
        dto.destination = d.getDestination();
        dto.estimated_arrival = d.getEstimated_arrival();
        dto.updated_at = d.getUpdated_at();
        dto.created_at = d.getCreated_at();
        return dto;
    }

    public String getDelivery_id() { return delivery_id; }
    public String getStatus() { return status; }
    public Delivery.RiderInfo getRider() { return rider; }
    public Delivery.ClientInfo getClient() { return client; }
    public String getBike_id() { return bike_id; }
    public Delivery.Destination getDestination() { return destination; }
    public String getEstimated_arrival() { return estimated_arrival; }
    public String getUpdated_at() { return updated_at; }
    public String getCreated_at() { return created_at; }
}
