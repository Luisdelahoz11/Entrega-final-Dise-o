package auth.dto;

/**
 * DTO para la petición de registro de nuevos usuarios en el sistema.
 */
public class UserRegisterRequestDto {
    private String name;
    private String email;
    private String password;
    private String role;

    public UserRegisterRequestDto() {}

    public UserRegisterRequestDto(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
