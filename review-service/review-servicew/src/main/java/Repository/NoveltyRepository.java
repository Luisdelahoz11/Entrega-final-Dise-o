package Repository;

import Model.Novelty;
import Util.MongoConnection;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;

import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

public class NoveltyRepository {

    private final MongoCollection<Document> collection =
            MongoConnection
                    .getDatabase()
                    .getCollection("Novelty");

    public long save(
            long userId,
            String role,
            String title,
            String description
    ) {

        long id =
                System.currentTimeMillis();

        Document doc =
                new Document("id", id)
                        .append("userId", userId)
                        .append("role", role)
                        .append("title", title)
                        .append("description", description)
                        .append("status", "ACTIVE")
                        .append(
                                "createdAt",
                                String.valueOf(
                                        System.currentTimeMillis()
                                )
                        );

        collection.insertOne(doc);

        return id;
    }

    public List<Novelty> findAll() {

        List<Novelty> list =
                new ArrayList<>();

        MongoCursor<Document> cursor =
                collection.find().iterator();

        while(cursor.hasNext()){

            Document d =
                    cursor.next();

            Novelty n =
                    new Novelty();

            n.setId(
    String.valueOf(
        d.getLong("id")
    )
);

            n.setUserId(
                    d.getLong("userId")
            );

            n.setRole(
                    d.getString("role")
            );

            n.setTitle(
                    d.getString("title")
            );

            n.setDescription(
                    d.getString("description")
            );

            n.setStatus(
                    d.getString("status")
            );

            n.setCreatedAt(
                    d.getString("createdAt")
            );

            list.add(n);
        }

        return list;
    }

    public boolean resolveNovelty(
            long id
    ) {

        return collection.updateOne(
                eq("id", id),
                set(
                        "status",
                        "RESOLVED"
                )
        ).getModifiedCount() > 0;
    }
}
