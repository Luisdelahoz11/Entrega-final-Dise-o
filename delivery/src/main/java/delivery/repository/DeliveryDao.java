package delivery.repository;

import delivery.model.Delivery;
import delivery.model.Rider;
import java.util.List;

/**
 * Interfaz DAO para operaciones de persistencia del Delivery Service.
 */
public interface DeliveryDao {
    Delivery create(Delivery delivery) throws Exception;
    Delivery findById(String deliveryId) throws Exception;
    Delivery assignRider(String deliveryId, String riderId) throws Exception;
    Delivery updateStatus(String deliveryId, String newStatus) throws Exception;
    List<Delivery> findByRider(String riderId) throws Exception;
    List<Delivery> findCompletedByRider(String riderId) throws Exception;
    List<Rider> findInactiveRiders(int days) throws Exception;
    boolean riderExists(String riderId) throws Exception;
}
