package warehouse.service;

import warehouse.exception.PartNotFoundException;
import warehouse.model.Part;
import warehouse.model.StockAlert;
import warehouse.repository.PartDao;
import warehouse.repository.StockAlertDao;
import warehouse.factory.DaoFactory;
import java.util.List;

/**
 * Servicio encargado de la auditoría y actualización del stock físico, y disparo de alertas de reposición.
 */
public class StockService {

    private final PartDao partDao = DaoFactory.getPartDao();
    private final StockAlertDao alertDao = DaoFactory.getStockAlertDao();
    private final AlertService alertSvc = new AlertService();

    public void actualizarStock(long partId, int nuevaCantidad) throws Exception {
        Part part = partDao.findById(partId);
        if (part == null) {
            throw new PartNotFoundException(partId);
        }

        part.setCurrentStock(nuevaCantidad);
        partDao.updateStock(partId, nuevaCantidad);

        // Dispara o revisa alertas por debajo del stock mínimo
        verificarStockMinimo(part);
    }

    public void verificarStockMinimo(Part part) throws Exception {
        if (part.getCurrentStock() <= part.getMinimumStock()) {
            boolean yaExiste = alertDao.existsPendingForPart(part.getId());
            if (!yaExiste) {
                alertDao.createAlert(part.getId());
                // Notificar de forma síncrona/asíncrona a través de REST
                alertSvc.notificarAlertaStock(
                    part.getName(),
                    part.getCurrentStock(),
                    part.getMinimumStock()
                );
            }
        }
    }

    public List<StockAlert> listarAlertasPendientes() throws Exception {
        return alertDao.findPending();
    }

    public void resolverAlerta(long alertId) throws Exception {
        alertDao.resolve(alertId);
    }
}
