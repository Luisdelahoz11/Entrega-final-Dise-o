package warehouse.repository;

import warehouse.model.StockAlert;
import java.util.List;

/**
 * Patrón DAO: Interfaz de abstracción para la gestión de Alertas de Stock.
 */
public interface StockAlertDao {
    boolean existsPendingForPart(long partId) throws Exception;
    void createAlert(long partId) throws Exception;
    List<StockAlert> findPending() throws Exception;
    void resolve(long alertId) throws Exception;
}
