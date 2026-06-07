package user.factory;

import user.repository.UserDao;
import user.repository.UserDaoImpl;

/**
 * Patrón Fábrica (Factory) para desacoplar e instanciar adecuadamente la persistencia.
 */
public class DaoFactory {

    private static UserDao userDaoInstance = new UserDaoImpl();

    public static UserDao getUserDao() {
        return userDaoInstance;
    }
}
