package payment.service;

import payment.exception.PromotionNotFoundException;
import payment.factory.DaoFactory;
import payment.model.Promotion;
import payment.repository.PromotionDao;
import payment.repository.TransactionDao;

import java.util.List;

public class PromotionService {

    private final PromotionDao promoDao = DaoFactory.getPromotionDao();
    private final TransactionDao txDao = DaoFactory.getTransactionDao();

    /**
     * Devuelve la mejor promoción aplicable para un cliente en un monto dado.
     */
    public Promotion encontrarAplicable(String clientId, long montoCOP) throws Exception {
        List<Promotion> activas = promoDao.findActive();
        int totalRentals = txDao.countApprovedByClient(clientId);

        Promotion mejor = null;
        for (Promotion p : activas) {
            if (montoCOP < p.getMinAmount()) continue;
            if (totalRentals < p.getMinRentals()) continue;

            // Se queda con la que tenga mayor porcentaje de descuento
            if (mejor == null || p.getDiscount() > mejor.getDiscount()) {
                mejor = p;
            }
        }
        return mejor;
    }

    public List<Promotion> listarActivas() throws Exception {
        return promoDao.findActive();
    }

    public List<Promotion> listarTodas() throws Exception {
        return promoDao.findAll();
    }

    public Promotion crear(String code, String description, double discount,
                          long minAmount, int minRentals, String validFrom, String validUntil) throws Exception {
        long id = promoDao.save(code, description, discount, minAmount, minRentals, validFrom, validUntil);
        return promoDao.findById(id);
    }

    public Promotion editar(long id, String description, double discount, String validUntil) throws Exception {
        if (promoDao.findById(id) == null) {
            throw new PromotionNotFoundException(id);
        }
        promoDao.update(id, description, discount, validUntil);
        return promoDao.findById(id);
    }

    public void eliminar(long id) throws Exception {
        if (promoDao.findById(id) == null) {
            throw new PromotionNotFoundException(id);
        }
        promoDao.deactivate(id);
    }

    public Promotion buscarPorCodigo(String code) throws Exception {
        Promotion p = promoDao.findByCode(code);
        if (p == null) {
            throw new PromotionNotFoundException(code);
        }
        return p;
    }
}
