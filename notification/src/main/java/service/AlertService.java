package service;

import model.Alert;
import repository.AlertRepository;

import java.util.List;

public class AlertService {

    private final AlertRepository repo =
            new AlertRepository();

    public long createAlert(
            String title,
            String message,
            String type
    ) throws Exception {

        return repo.save(
                title,
                message,
                type,
                "ACTIVE"
        );
    }

    public List<Alert> getAll()
            throws Exception {

        return repo.findAll();
    }
    
    public boolean resolveAlert(long id)
        throws Exception {

    return repo.resolveAlert(id);
}
}
