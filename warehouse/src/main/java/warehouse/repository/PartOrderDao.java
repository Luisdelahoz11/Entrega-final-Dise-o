package warehouse.repository;

import warehouse.model.PartOrder;
import java.util.List;

/**
 * Patrón DAO: Interfaz de abstracción para la entrega de repuestos en el taller.
 */
public interface PartOrderDao {
    long save(long partId, String mechanicId, String maintenanceId, int quantity) throws Exception;
    PartOrder findById(long id) throws Exception;
    List<PartOrder> findAll() throws Exception;
    List<PartOrder> findByStatus(String status) throws Exception;
    List<PartOrder> findByMechanic(String mechanicId) throws Exception;
    List<PartOrder> findByPeriod(String from, String to) throws Exception;
    void updateStatus(long orderId, String newStatus) throws Exception;
}
