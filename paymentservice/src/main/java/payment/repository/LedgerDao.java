package payment.repository;

import payment.model.LedgerEntry;
import java.util.List;

public interface LedgerDao {
    long save(String type, String reference, long amountCOP,
             String description, String ownerId) throws Exception;
             
    long saveWithClient(String type, String reference, long amountCOP,
                       String clientId, String ownerId, String description) throws Exception;
                       
    LedgerEntry findById(long id) throws Exception;
    
    long sumByType(String type, String from, String to) throws Exception;
    
    long sumByOwnerAndType(String ownerId, String type, String from, String to) throws Exception;
    
    List<LedgerEntry> findByOwner(String ownerId, String from, String to) throws Exception;
}
