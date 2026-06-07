package payment.repository;

import payment.model.Promotion;
import java.util.List;

public interface PromotionDao {
    long save(String code, String description, double discount, long minAmount,
             int minRentals, String validFrom, String validUntil) throws Exception;
             
    void update(long id, String description, double discount, String validUntil) throws Exception;
    
    void deactivate(long id) throws Exception;
    
    Promotion findById(long id) throws Exception;
    
    Promotion findByCode(String code) throws Exception;
    
    List<Promotion> findActive() throws Exception;
    
    List<Promotion> findAll() throws Exception;
}
