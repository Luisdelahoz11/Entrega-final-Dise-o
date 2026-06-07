package warehouse.service;

import warehouse.exception.PartNotFoundException;
import warehouse.model.Part;
import warehouse.repository.PartDao;
import warehouse.factory.DaoFactory;
import java.util.List;

/**
 * Servicio encargado de gestionar las operaciones de negocio sobre los
 * Repuestos del Almacén.
 */
public class PartService {

    private final PartDao partDao = DaoFactory.getPartDao();

    public List<Part> buscar(String query) throws Exception {
        return partDao.findByNameOrCode(query);
    }

    public Part obtenerPorId(long id) throws Exception {
        Part part = partDao.findById(id);
        if (part == null) {
            throw new PartNotFoundException(id);
        }
        return part;
    }

    public List<Part> listarTodos() throws Exception {
        return partDao.findAll();
    }

    public void solicitarNuevoRepuesto(String name, String description, String category) throws Exception {
        partDao.saveRequest(name, description, category);
    }
    // Agrega este método al final de tu clase PartService

    public List<java.util.Map<String, Object>> getPartsDemand(String from, String to) throws Exception {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias para el reporte de demanda");
        }
        return partDao.getDemand(from, to);
    }
}
