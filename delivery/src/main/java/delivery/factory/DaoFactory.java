package delivery.factory;

import delivery.repository.DeliveryDao;
import delivery.repository.DeliveryDaoImpl;

/**
 * Patrón Factory: centraliza la creación de DAOs desacoplando la capa de servicio
 * de las implementaciones concretas de persistencia.
 */
public class DaoFactory {
    private static final DeliveryDao deliveryDao = new DeliveryDaoImpl();

    public static DeliveryDao getDeliveryDao() {
        return deliveryDao;
    }
}
