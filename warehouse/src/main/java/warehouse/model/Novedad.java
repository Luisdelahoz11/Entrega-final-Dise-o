package warehouse.model;

/**
 * Modelo para el reporte de novedades e incidencias por mecánicos o clientes.
 * Mapeado de la tabla "novedades".
 */
public class Novedad {
    private long id;
    private String userId;
    private String role; // MECANICO | CLIENTE
    private String title;
    private String description;
    private String createdAt;

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
