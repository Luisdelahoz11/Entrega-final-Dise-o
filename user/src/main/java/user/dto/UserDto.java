package user.dto;

/**
 * DTO para la transferencia de perfiles de usuario sin exponer contraseñas ni hashes de seguridad.
 */
public class UserDto {
    private long id;
    private String name;
    private String email;
    private String role;
    private String phone;
    private String address;
    private boolean active;

    public UserDto() {}

    public UserDto(long id, String name, String email, String role, String phone, String address, boolean active) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.address = address;
        this.active = active;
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
}
