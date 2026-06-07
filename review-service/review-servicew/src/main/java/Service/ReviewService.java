package Service;

import Client.NotificationClient;
import Model.Review;
import Model.Novelty;
import Repository.ReviewRepository;
import Repository.NoveltyRepository;

import java.util.List;

public class ReviewService {

    private final ReviewRepository reviewRepo
            = new ReviewRepository();

    private final NoveltyRepository noveltyRepo
            = new NoveltyRepository();

    private final NotificationClient client
            = new NotificationClient();

    public long createReview(long userId, int bikeId, String type, int rating, String comment) throws Exception {
        return reviewRepo.save(userId, bikeId, type, rating, comment);
    }

    public List<Review> getReviews()
            throws Exception {

        return reviewRepo.findAll();
    }

    public long createNovelty(
            long userId,
            String role,
            String title,
            String description
    ) throws Exception {

        long id
                = noveltyRepo.save(
                        userId,
                        role,
                        title,
                        description
                );

        client.send(
                "NOVELTY_CREATED",
                "ADMIN",
                "Nueva novedad registrada"
        );

        return id;
    }

    public List<Novelty> getNovelties()
            throws Exception {

        return noveltyRepo.findAll();
    }

    public boolean resolveNovelty(long id)
            throws Exception {

        return noveltyRepo.resolveNovelty(id);
    }

    public List<java.util.Map<String, Object>> getAverageRatings() throws Exception {
        return reviewRepo.getAverageRatingsByBike();
    }
}
