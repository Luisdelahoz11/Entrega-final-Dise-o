package service;

import repository.NotificationRepository;
import java.util.List;
import model.Notification;

public class NotificationService {

    private final NotificationRepository repo =
            new NotificationRepository();
    
    public long sendNotification(
            String event,
            String recipient,
            String channel,
            String message
    ) throws Exception {

        return repo.save(
                event,
                recipient,
                channel,
                message,
                "SENT"
        );
    }
    public List<Notification> getAll()
        throws Exception {

    return repo.findAll();
}
              
}
