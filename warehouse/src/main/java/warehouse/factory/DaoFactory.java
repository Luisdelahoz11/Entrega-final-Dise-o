package warehouse.factory;

import warehouse.repository.*;

/**
 * Patrón Fábrica (Factory): Abstrae y automatiza la instanciación de los componentes de persistencia.
 * Desacopla la lógica de negocio y servicios de la implementación de base de datos específica (SQL / PostgreSQL).
 */
public class DaoFactory {

    private static final PartDao partDao = new PartDaoImpl();
    private static final StockAlertDao stockAlertDao = new StockAlertDaoImpl();
    private static final PartOrderDao partOrderDao = new PartOrderDaoImpl();
    private static final NovedadDao novedadDao = new NovedadDaoImpl();

    public static PartDao getPartDao() {
        return partDao;
    }

    public static StockAlertDao getStockAlertDao() {
        return stockAlertDao;
    }

    public static PartOrderDao getPartOrderDao() {
        return partOrderDao;
    }

    public static NovedadDao getNovedadDao() {
        return novedadDao;
    }
}
