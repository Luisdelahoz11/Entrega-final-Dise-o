package payment.factory;

import payment.repository.*;

/**
 * Patrón Fábrica (Factory): Abstrae y automatiza la creación de los DAOs
 * desacoplándolos de las capas de negocio/servicios.
 */
public class DaoFactory {

    private static TransactionDao transactionDaoInstance;
    private static PromotionDao promotionDaoInstance;
    private static LedgerDao ledgerDaoInstance;
    private static OwnerBalanceDao ownerBalanceDaoInstance;

    public static synchronized TransactionDao getTransactionDao() {
        if (transactionDaoInstance == null) {
            transactionDaoInstance = new TransactionDaoImpl();
        }
        return transactionDaoInstance;
    }

    public static synchronized PromotionDao getPromotionDao() {
        if (promotionDaoInstance == null) {
            promotionDaoInstance = new PromotionDaoImpl();
        }
        return promotionDaoInstance;
    }

    public static synchronized LedgerDao getLedgerDao() {
        if (ledgerDaoInstance == null) {
            ledgerDaoInstance = new LedgerDaoImpl();
        }
        return ledgerDaoInstance;
    }

    public static synchronized OwnerBalanceDao getOwnerBalanceDao() {
        if (ownerBalanceDaoInstance == null) {
            ownerBalanceDaoInstance = new OwnerBalanceDaoImpl();
        }
        return ownerBalanceDaoInstance;
    }
}
