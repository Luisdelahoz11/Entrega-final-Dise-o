package report.factory;

import report.repository.ReportDao;
import report.repository.ReportDaoImpl;

/**
 * Patrón Factory: centraliza la creación de DAOs desacoplando la capa de servicio
 * de las implementaciones concretas de persistencia.
 */
public class DaoFactory {
    private static final ReportDao reportDao = new ReportDaoImpl();

    public static ReportDao getReportDao() {
        return reportDao;
    }
}
