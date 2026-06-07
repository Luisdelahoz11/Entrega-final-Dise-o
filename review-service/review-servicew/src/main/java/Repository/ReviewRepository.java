package Repository;

import Model.Review;
import Util.MongoConnection;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import org.bson.Document;
import java.util.*;

public class ReviewRepository {

    private final MongoCollection<Document> collection = MongoConnection.getDatabase().getCollection("Review");

    // CORRECCIÓN: Agregar bikeId a los parámetros
    public long save(long userId, int bikeId, String type, int rating, String comment) {
        long id = System.currentTimeMillis();
        Document doc = new Document("id", id)
                .append("userId", userId)
                .append("bikeId", bikeId) // <--- Ahora se guarda el ID de la bici
                .append("type", type)
                .append("rating", rating)
                .append("comment", comment)
                .append("createdAt", String.valueOf(System.currentTimeMillis()));

        collection.insertOne(doc);
        return id;
    }

    public List<Map<String, Object>> getAverageRatingsByBike() {
        List<Map<String, Object>> result = new ArrayList<>();
        // Agrupar por bikeId y calcular promedio
        collection.aggregate(Arrays.asList(
                Aggregates.group("$bikeId", Accumulators.avg("avgRating", "$rating"))
        )).forEach(doc -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("bike_id", doc.get("_id"));
            map.put("average_rating", doc.get("avgRating"));
            result.add(map);
        });
        return result;
    }

    public List<Review> findAll() {
        List<Review> list = new ArrayList<>();
        MongoCursor<Document> cursor = collection.find().iterator();
        while (cursor.hasNext()) {
            Document d = cursor.next();
            Review r = new Review();
            r.setId(String.valueOf(d.get("id"))); // Se extrae como Object para evitar errores de tipo
            r.setUserId(d.getLong("userId"));
            r.setBikeId(d.getInteger("bikeId", 0)); // <--- Extraer bikeId
            r.setType(d.getString("type"));
            r.setRating(d.getInteger("rating"));
            r.setComment(d.getString("comment"));
            r.setCreatedAt(d.getString("createdAt"));
            list.add(r);
        }
        return list;
    }
}