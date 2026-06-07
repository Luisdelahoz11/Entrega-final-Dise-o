package user.dto;

import java.sql.Timestamp;

/**
 * DTO que reporta los empleados (por ejemplo, mecánicos o repartidores) inactivos
 * por un período específico.
 */
public class InactiveMechanicDto {
    private long id;
    private String name;
    private String role;
    private Timestamp lastActivity;
    private int daysInactive;
    private int assignedMaintenances;

    public InactiveMechanicDto() {}

    public InactiveMechanicDto(long id, String name, String role, Timestamp lastActivity, int daysInactive, int assignedMaintenances) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.lastActivity = lastActivity;
        this.daysInactive = daysInactive;
        this.assignedMaintenances = assignedMaintenances;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Timestamp getLastActivity() { return lastActivity; }
    public void setLastActivity(Timestamp lastActivity) { this.lastActivity = lastActivity; }

    public int getDaysInactive() { return daysInactive; }
    public void setDaysInactive(int daysInactive) { this.daysInactive = daysInactive; }

    public int getAssignedMaintenances() { return assignedMaintenances; }
    public void setAssignedMaintenances(int assignedMaintenances) { this.assignedMaintenances = assignedMaintenances; }
}
