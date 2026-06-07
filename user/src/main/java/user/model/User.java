package user.model;

import java.sql.Timestamp;

/**
 * Entidad de dominio de usuario para la capa de gestión de perfiles (User Service).
 */
public class User {
    private long id;
    private String name;
    private String email;
    private String role;
    private String phone;
    private String address;
    private boolean active;
    private Timestamp lastActivity;
    private Timestamp createdAt;

    public User() {}

    public User(long id, String name, String email, String role, String phone, String address, boolean active, Timestamp lastActivity, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.address = address;
        this.active = active;
        this.lastActivity = lastActivity;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getLastActivity() { return lastActivity; }
    public void setLastActivity(Timestamp lastActivity) { this.lastActivity = lastActivity; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
