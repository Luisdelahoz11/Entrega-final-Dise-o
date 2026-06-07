package payment.repository;

import payment.model.Transaction;
import java.util.List;

public interface TransactionDao {
    boolean existsApproved(String reference) throws Exception;
    
    long save(String wompiId, String reference, String clientId,
             String clientEmail, long amountCOP, String status,
             String paymentMethod, String promoApplied) throws Exception;
             
    void updateStatus(String wompiId, String newStatus) throws Exception;
    
    Transaction findById(long id) throws Exception;
    
    Transaction findByWompiId(String wompiId) throws Exception;
    
    List<Transaction> findByClientId(String clientId) throws Exception;
    
    int countApprovedByClient(String clientId) throws Exception;
}
