package delivery.model;

public class Rider {
    private String id;
    private String name;
    private String phone;
    private String status;
    private String last_delivery_at;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLast_delivery_at() { return last_delivery_at; }
    public void setLast_delivery_at(String last_delivery_at) { this.last_delivery_at = last_delivery_at; }
}
