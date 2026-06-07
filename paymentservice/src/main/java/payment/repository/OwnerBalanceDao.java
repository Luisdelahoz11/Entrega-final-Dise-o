package payment.repository;

import payment.model.OwnerBalance;

public interface OwnerBalanceDao {
    void upsertBalance(String ownerId, String type, long amountCOP) throws Exception;
    
    OwnerBalance findByOwnerId(String ownerId) throws Exception;
    
    void recalculate(String ownerId, long totalEarnings, long totalCosts) throws Exception;
}
