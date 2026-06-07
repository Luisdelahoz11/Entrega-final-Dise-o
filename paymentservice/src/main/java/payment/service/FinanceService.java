package payment.service;

import payment.factory.DaoFactory;
import payment.model.LedgerEntry;
import payment.model.OwnerBalance;
import payment.repository.LedgerDao;
import payment.repository.OwnerBalanceDao;

import java.util.List;

public class FinanceService {

    private final LedgerDao ledgerDao = DaoFactory.getLedgerDao();
    private final OwnerBalanceDao ownerBalanceDao = DaoFactory.getOwnerBalanceDao();

    public long sumarIngresos(String from, String to) throws Exception {
        return ledgerDao.sumByType("INGRESO", from, to);
    }

    public long sumarEgresos(String from, String to) throws Exception {
        return ledgerDao.sumByType("EGRESO", from, to);
    }

    public OwnerBalance balanceArrendador(String ownerId, String from, String to) throws Exception {
        long earnings = ledgerDao.sumByOwnerAndType(ownerId, "INGRESO", from, to);
        long costs = ledgerDao.sumByOwnerAndType(ownerId, "EGRESO", from, to);

        OwnerBalance balance = new OwnerBalance();
        balance.setOwnerId(ownerId);
        balance.setTotalEarnings(earnings);
        balance.setTotalCosts(costs);
        balance.setNetBalance(earnings - costs);
        balance.setLastUpdated(java.time.Instant.now().toString());
        return balance;
    }

    public LedgerEntry registrarMovimiento(String type, String reference, long amountCOP,
                                          String description, String ownerId) throws Exception {
        long id = ledgerDao.save(type, reference, amountCOP, description, ownerId);

        // Actualizar el balance acumulativo persistido del arrendador si se proporciona un ID de dueño
        if (ownerId != null && !ownerId.trim().isEmpty()) {
            ownerBalanceDao.upsertBalance(ownerId, type, amountCOP);
        }

        return ledgerDao.findById(id);
    }

    public List<LedgerEntry> movimientosPorArrendador(String ownerId, String from, String to) throws Exception {
        return ledgerDao.findByOwner(ownerId, from, to);
    }
}
