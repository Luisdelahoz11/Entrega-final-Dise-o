package delivery.service;

import delivery.dto.DeliveryResponseDto;
import delivery.exception.ApiException;
import delivery.factory.DaoFactory;
import delivery.model.Delivery;
import delivery.model.Rider;
import delivery.repository.DeliveryDao;

import java.util.List;
import java.util.Set;

/**
 * Capa de negocio del Delivery Service.
 * Aplica validaciones de dominio antes de delegar al DAO.
 */
public class DeliveryService {

    private static final Set<String> VALID_STATUSES = Set.of("PENDIENTE", "EN_CAMINO", "ENTREGADO");

    private final DeliveryDao deliveryDao;

    public DeliveryService() {
        this.deliveryDao = DaoFactory.getDeliveryDao();
    }

    // Constructor para tests (inyección de dependencias)
    public DeliveryService(DeliveryDao deliveryDao) {
        this.deliveryDao = deliveryDao;
    }

    public DeliveryResponseDto createDelivery(Delivery delivery) {
        try {
            if (delivery.getDelivery_id() == null || delivery.getDelivery_id().isBlank())
                throw new ApiException(400, "delivery_id es obligatorio");
            if (delivery.getBike_id() == null || delivery.getBike_id().isBlank())
                throw new ApiException(400, "bike_id es obligatorio");
            if (delivery.getClient() == null || delivery.getClient().id == null)
                throw new ApiException(400, "client.id es obligatorio");
            if (delivery.getDestination() == null || delivery.getDestination().address == null)
                throw new ApiException(400, "destination.address es obligatoria");

            Delivery created = deliveryDao.create(delivery);
            return DeliveryResponseDto.from(created);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error creando entrega: " + e.getMessage());
        }
    }

    public DeliveryResponseDto getDelivery(String deliveryId) {
        try {
            Delivery d = deliveryDao.findById(deliveryId);
            if (d == null) throw new ApiException(404, "Entrega no encontrada: " + deliveryId);
            return DeliveryResponseDto.from(d);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error obteniendo entrega: " + e.getMessage());
        }
    }

    public DeliveryResponseDto assignRider(String deliveryId, String riderId) {
        try {
            if (!deliveryDao.riderExists(riderId))
                throw new ApiException(404, "El repartidor con id '" + riderId + "' no existe");

            Delivery d = deliveryDao.findById(deliveryId);
            if (d == null) throw new ApiException(404, "Entrega no encontrada: " + deliveryId);

            if (!"PENDIENTE".equals(d.getStatus()))
                throw new ApiException(400, "Solo se puede asignar repartidor a entregas en estado PENDIENTE");

            Delivery updated = deliveryDao.assignRider(deliveryId, riderId);
            return DeliveryResponseDto.from(updated);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error asignando repartidor: " + e.getMessage());
        }
    }

    public DeliveryResponseDto updateStatus(String deliveryId, String newStatus) {
        try {
            if (!VALID_STATUSES.contains(newStatus))
                throw new ApiException(400, "Estado inválido. Use: PENDIENTE, EN_CAMINO o ENTREGADO");

            Delivery d = deliveryDao.findById(deliveryId);
            if (d == null) throw new ApiException(404, "Entrega no encontrada: " + deliveryId);

            Delivery updated = deliveryDao.updateStatus(deliveryId, newStatus);
            return DeliveryResponseDto.from(updated);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error actualizando estado: " + e.getMessage());
        }
    }

    public List<Delivery> getDeliveriesByRider(String riderId) {
        try {
            return deliveryDao.findByRider(riderId);
        } catch (Exception e) {
            throw new ApiException(500, "Error obteniendo entregas del repartidor: " + e.getMessage());
        }
    }

    public List<Delivery> getCompletedByRider(String riderId) {
        try {
            return deliveryDao.findCompletedByRider(riderId);
        } catch (Exception e) {
            throw new ApiException(500, "Error obteniendo historial: " + e.getMessage());
        }
    }

    public List<Rider> getInactiveRiders(int days) {
        try {
            if (days <= 0) days = 7;
            return deliveryDao.findInactiveRiders(days);
        } catch (Exception e) {
            throw new ApiException(500, "Error obteniendo repartidores inactivos: " + e.getMessage());
        }
    }
}
