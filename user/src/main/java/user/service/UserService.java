package user.service;

import user.dto.UserDto;
import user.dto.InactiveMechanicDto;
import user.exception.ApiException;
import user.factory.DaoFactory;
import user.model.User;
import user.repository.UserDao;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de Negocio de Gestión de Perfiles (User Service):
 * Implementa las reglas y flujos de negocio definidos en la especificación de arquitectura.
 */
public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = DaoFactory.getUserDao();
    }

    public UserDto obtenerPerfilPorId(long id) {
        try {
            User user = userDao.findById(id);
            if (user == null) {
                throw new ApiException(404, "Perfil de usuario no encontrado con ID: " + id);
            }
            return mapToDto(user);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error de base de datos consultando perfil: " + e.getMessage());
        }
    }

    public UserDto obtenerPerfilPorEmail(String email) {
        try {
            User user = userDao.findByEmail(email);
            if (user == null) {
                throw new ApiException(404, "Perfil de usuario no encontrado con Email: " + email);
            }
            return mapToDto(user);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error de base de datos consultando perfil por email: " + e.getMessage());
        }
    }

    public List<UserDto> listarUsuariosPorRol(String roleFilter) {
        try {
            List<User> users = userDao.listAll(roleFilter);
            List<UserDto> dtos = new ArrayList<>();
            for (User u : users) {
                dtos.add(mapToDto(u));
            }
            return dtos;
        } catch (Exception e) {
            throw new ApiException(500, "Error listando perfiles de usuario: " + e.getMessage());
        }
    }

    public UserDto actualizarPerfil(long id, UserDto dto) {
        try {
            User user = userDao.findById(id);
            if (user == null) {
                throw new ApiException(404, "Imposible actualizar: Usuario no existe.");
            }

            // Actualizamos campos permitidos
            user.setName(dto.getName());
            user.setPhone(dto.getPhone());
            user.setAddress(dto.getAddress());
            user.setActive(dto.isActive());
            user.setLastActivity(new Timestamp(System.currentTimeMillis()));

            boolean success = userDao.update(user);
            if (!success) {
                throw new ApiException(500, "Fracasó la actualización del usuario.");
            }

            return mapToDto(user);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error actualizando perfil del usuario: " + e.getMessage());
        }
    }

    public void eliminarUsuario(long id) {
        try {
            boolean success = userDao.delete(id);
            if (!success) {
                throw new ApiException(404, "El usuario a desactivar no existe.");
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error de conexión desactivando usuario: " + e.getMessage());
        }
    }

    public List<InactiveMechanicDto> listarMecanicosInactivos(int diasInactivos) {
        try {
            return userDao.listInactiveMechanics(diasInactivos);
        } catch (Exception e) {
            throw new ApiException(500, "Error procesando reporte de mecánicos inactivos: " + e.getMessage());
        }
    }

    private UserDto mapToDto(User u) {
        return new UserDto(
            u.getId(), u.getName(), u.getEmail(), u.getRole(),
            u.getPhone(), u.getAddress(), u.isActive()
        );
    }
}
