package delivery.model;

public class Delivery {

    private String delivery_id;
    private String status;
    private RiderInfo rider;
    private ClientInfo client;
    private String bike_id;
    private Destination destination;
    private String estimated_arrival;
    private String updated_at;
    private String created_at;

    public static class RiderInfo {
        public String id;
        public String name;
        public String phone;
        public RiderInfo() {}
        public RiderInfo(String id, String name, String phone) {
            this.id = id; this.name = name; this.phone = phone;
        }
    }

    public static class ClientInfo {
        public String id;
        public String name;
        public ClientInfo() {}
        public ClientInfo(String id, String name) {
            this.id = id; this.name = name;
        }
    }

    public static class Destination {
        public String address;
        public double lat;
        public double lng;
        public Destination() {}
        public Destination(String address, double lat, double lng) {
            this.address = address; this.lat = lat; this.lng = lng;
        }
    }

    public String getDelivery_id() { return delivery_id; }
    public void setDelivery_id(String delivery_id) { this.delivery_id = delivery_id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public RiderInfo getRider() { return rider; }
    public void setRider(RiderInfo rider) { this.rider = rider; }
    public ClientInfo getClient() { return client; }
    public void setClient(ClientInfo client) { this.client = client; }
    public String getBike_id() { return bike_id; }
    public void setBike_id(String bike_id) { this.bike_id = bike_id; }
    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
    public String getEstimated_arrival() { return estimated_arrival; }
    public void setEstimated_arrival(String e) { this.estimated_arrival = e; }
    public String getUpdated_at() { return updated_at; }
    public void setUpdated_at(String u) { this.updated_at = u; }
    public String getCreated_at() { return created_at; }
    public void setCreated_at(String c) { this.created_at = c; }
}
