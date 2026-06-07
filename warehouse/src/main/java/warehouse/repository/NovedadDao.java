package warehouse.repository;

import warehouse.model.Novedad;
import java.util.List;

/**
 * Patrón DAO: Interfaz de abstracción para la gestión de novedades o incidencias.
 */
public interface NovedadDao {
    long save(String userId, String role, String title, String description) throws Exception;
    Novedad findById(long id) throws Exception;
    List<Novedad> findByUser(String userId) throws Exception;
    List<Novedad> findAll() throws Exception;
    void update(long id, String title, String description) throws Exception;
    void delete(long id) throws Exception;
}
