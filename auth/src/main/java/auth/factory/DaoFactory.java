package auth.factory;

import auth.repository.UserDao;
import auth.repository.UserDaoImpl;

/**
 * Patrón Fábrica (Factory):
 * Abstrae la instanciación de la capa de acceso a datos para desacoplar el origen de persistencia SQL.
 */
public class DaoFactory {

    private static UserDao userDaoInstance = new UserDaoImpl();

    public static UserDao getUserDao() {
        return userDaoInstance;
    }
}
