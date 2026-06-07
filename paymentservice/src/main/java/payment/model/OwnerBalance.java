package payment.model;

/**
 * Balance contable acumulado por un arrendador a nivel de base de datos.
 * Se actualiza de forma asíncrona o sincrónica con base en los movimientos.
 */
public class OwnerBalance {
    private String ownerId;
    private long totalEarnings;  // Suma acumulada de INGRESOS
    private long totalCosts;     // Suma acumulada de EGRESOS
    private long netBalance;     // totalEarnings - totalCosts
    private String lastUpdated;

    // Getters y Setters
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public long getTotalEarnings() { return totalEarnings; }
    public void setTotalEarnings(long totalEarnings) { this.totalEarnings = totalEarnings; }

    public long getTotalCosts() { return totalCosts; }
    public void setTotalCosts(long totalCosts) { this.totalCosts = totalCosts; }

    public long getNetBalance() { return netBalance; }
    public void setNetBalance(long netBalance) { this.netBalance = netBalance; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}
