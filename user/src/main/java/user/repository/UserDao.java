package user.repository;

import user.model.User;
import user.dto.InactiveMechanicDto;

import java.util.List;

/**
 * Interface DAO que desacopla la persistencia del sistema de usuarios del
 * negocio.
 */
public interface UserDao {

    User findById(long id) throws Exception;

    User findByEmail(String email) throws Exception;

    List<User> listAll(String roleFilter) throws Exception;

    boolean save(User user) throws Exception;

    boolean update(User user) throws Exception;

    boolean delete(long id) throws Exception;

    List<InactiveMechanicDto> listInactiveMechanics(int minDaysInactive) throws Exception;
}
