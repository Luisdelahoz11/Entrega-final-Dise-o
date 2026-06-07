package auth.service;

import auth.dto.UserLoginRequestDto;
import auth.dto.UserRegisterRequestDto;
import auth.dto.UserResponseDto;
import auth.exception.ApiException;
import auth.factory.DaoFactory;
import auth.model.User;
import auth.repository.UserDao;
import auth.util.JwtUtil;
import auth.util.UserServiceClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = DaoFactory.getUserDao();
    }

    public UserResponseDto registrarUsuario(UserRegisterRequestDto dto) {
        try {
            if (userDao.existsByEmail(dto.getEmail())) {
                throw new ApiException(400, "El correo electrónico ya se encuentra registrado.");
            }

            String hashedPassword = hashPassword(dto.getPassword());
            String role = (dto.getRole() != null) ? dto.getRole().toUpperCase() : "CLIENTE";

            // 1. Guardar en BD de Auth
            long authId = userDao.save(dto.getName(), dto.getEmail(), hashedPassword, role);

            // 2. Replicar en User Service
            boolean perfilCreado = UserServiceClient.registrarPerfilUsuario(
                    authId, dto.getName(), dto.getEmail(), role
            );

            // 3. Generar JWT (Llama al método del JwtUtil que te paso abajo)
            String token = JwtUtil.generateToken(dto.getEmail(), role);

            return new UserResponseDto(authId, dto.getName(), dto.getEmail(), role, token);

        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error de registro: " + e.getMessage());
        }
    }

    public UserResponseDto iniciarSesion(UserLoginRequestDto dto) {
        try {
            User user = userDao.findByEmail(dto.getEmail());
            if (user == null) {
                throw new ApiException(401, "Credenciales incorrectas.");
            }

            String incomingHashed = hashPassword(dto.getPassword());
            if (!user.getPasswordHash().equals(incomingHashed)) {
                throw new ApiException(401, "Credenciales incorrectas.");
            }

            // Generar Token
            String token = JwtUtil.generateToken(user.getEmail(), user.getRole());

            return new UserResponseDto(user.getId(), user.getName(), user.getEmail(), user.getRole(), token);

        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error en el login: " + e.getMessage());
        }
    }

    public UserResponseDto obtenerPerfilPorEmail(String email) {
        try {
            String userJson = UserServiceClient.obtenerPerfilPorEmail(email);

            if (userJson == null) {
                throw new ApiException(404, "Perfil no encontrado.");
            }

            // Usamos extractField del nuevo JwtUtil para sacar los datos del JSON
            String name = JwtUtil.extractField(userJson, "name");
            String role = JwtUtil.extractField(userJson, "role");
            String idStr = JwtUtil.extractField(userJson, "id");
            long id = (idStr != null) ? Long.parseLong(idStr) : 0L;

            return new UserResponseDto(id, name, email, role, null);

        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(500, "Error obteniendo perfil: " + e.getMessage());
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error SHA-256", e);
        }
    }
}