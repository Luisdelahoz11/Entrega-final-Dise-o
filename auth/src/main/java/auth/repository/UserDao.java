package auth.repository;

import auth.model.User;

/**
 * Patrón DAO (Data Access Object):
 * Define la interfaz de persistencia segura de usuarios en la base de datos de Postgres.
 */
public interface UserDao {
    User findByEmail(String email) throws Exception;
    boolean existsByEmail(String email) throws Exception;
    long save(String name, String email, String hashedPassword, String role) throws Exception;
}
