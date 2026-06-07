package warehouse.service;

import warehouse.exception.InsufficientStockException;
import warehouse.exception.PartNotFoundException;
import warehouse.model.Part;
import warehouse.model.PartOrder;
import warehouse.repository.PartDao;
import warehouse.repository.PartOrderDao;
import warehouse.factory.DaoFactory;
import java.util.List;

/**
 * Servicio encargado de gestionar las entregas u órdenes de repuestos requeridas por mecánicos.
 */
public class OrderService {

    private final PartDao partDao = DaoFactory.getPartDao();
    private final PartOrderDao orderDao = DaoFactory.getPartOrderDao();
    private final StockService stockSvc = new StockService();

    public PartOrder registrarEntrega(long partId, String mechanicId, String maintenanceId, int quantity) throws Exception {
        // 1. Verificar existencia
        Part part = partDao.findById(partId);
        if (part == null) {
            throw new PartNotFoundException(partId);
        }

        // 2. Verificar disponibilidad de stock
        if (part.getCurrentStock() < quantity) {
            throw new InsufficientStockException(part.getName(), part.getCurrentStock());
        }

        // 3. Descontar las unidades
        int nuevoStock = part.getCurrentStock() - quantity;
        partDao.updateStock(partId, nuevoStock);
        part.setCurrentStock(nuevoStock);

        // 4. Guardar orden de despacho
        long orderId = orderDao.save(partId, mechanicId, maintenanceId, quantity);

        // 5. Verificar si bajó de la línea de stock seguro
        stockSvc.verificarStockMinimo(part);

        // 6. Devolver el registro completo de entrega
        return orderDao.findById(orderId);
    }

    public List<PartOrder> listar(String status) throws Exception {
        if (status != null && !status.trim().isEmpty()) {
            return orderDao.findByStatus(status);
        }
        return orderDao.findAll();
    }

    public List<PartOrder> historialPorMecanico(String mechanicId) throws Exception {
        return orderDao.findByMechanic(mechanicId);
    }

    public void confirmarPedido(long orderId) throws Exception {
        orderDao.updateStatus(orderId, "CONFIRMADO");
    }
}
