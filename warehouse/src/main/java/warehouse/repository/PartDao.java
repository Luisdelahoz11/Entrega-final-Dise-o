package warehouse.repository;

import warehouse.model.Part;
import java.util.List;
import java.util.Map;

/**
 * Patrón DAO: Interfaz de abstracción para la persistencia de Repuestos y
 * Piezas.
 */
public interface PartDao {

    Part findById(long id) throws Exception;

    List<Part> findByNameOrCode(String query) throws Exception;

    List<Part> findAll() throws Exception;

    List<Map<String, Object>> getDemand(String from, String to) throws Exception;

    void updateStock(long partId, int newStock) throws Exception;

    void saveRequest(String name, String description, String category) throws Exception;
}
