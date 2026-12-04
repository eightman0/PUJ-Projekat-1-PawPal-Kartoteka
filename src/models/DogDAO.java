package models;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import service.ActivityLogger;

import java.util.ArrayList;
import java.util.List;

public class DogDAO {

    private final MongoCollection<Document> collection;
    private final ActivityLogger logger;

    public DogDAO(MongoDatabase database, ActivityLogger logger) {
        this.collection = database.getCollection("Psi");
        this.logger = logger;
    }

    public void seedIfEmpty() {
        if (collection.countDocuments() > 0) {
            return;
        }
        insert(new Dog(null, "Rex", 3, "Mješanac", "U skloništu", "Srednji"));
        insert(new Dog(null, "Luna", 2, "Labrador", "U skloništu", "Veliki"));
        insert(new Dog(null, "Boris", 7, "Mješanac", "U skloništu", "Srednji"));
        insert(new Dog(null, "Zara", 1, "Husky", "U skloništu", "Veliki"));
        logger.log("SEED: upisani početni podaci (4 psa)");
    }

    public void insert(Dog dog) {
        Document doc = new Document("ime", dog.getName())
                .append("dob", dog.getAge())
                .append("pasmina", dog.getBreed())
                .append("status", dog.getStatus())
                .append("velicina", dog.getSize());
        collection.insertOne(doc);
        logger.log("UPIS: " + dog + " [id=" + doc.getObjectId("_id").toHexString() + "]");
    }

    public List<Dog> findAll() {
        List<Dog> result = new ArrayList<>();
        for (Document d : collection.find().sort(Sorts.ascending("_id"))) {
            result.add(fromDocument(d));
        }
        return result;
    }

    public void update(Dog dog) {
        var res = collection.updateOne(
                Filters.eq("_id", new ObjectId(dog.getId())),
                Updates.combine(
                        Updates.set("ime", dog.getName()),
                        Updates.set("dob", dog.getAge()),
                        Updates.set("pasmina", dog.getBreed()),
                        Updates.set("status", dog.getStatus()),
                        Updates.set("velicina", dog.getSize())));
        if (res.getMatchedCount() == 0) {
            throw new IllegalStateException("Pas više ne postoji u bazi.");
        }
        logger.log("AŽURIRANJE: " + dog + " [id=" + dog.getId() + "]");
    }

    public void delete(Dog dog) {
        var res = collection.deleteOne(Filters.eq("_id", new ObjectId(dog.getId())));
        if (res.getDeletedCount() == 0) {
            throw new IllegalStateException("Pas više ne postoji u bazi.");
        }
        logger.log("BRISANJE: " + dog + " [id=" + dog.getId() + "]");
    }

    public void adopt(Dog dog) {
        var res = collection.updateOne(
                Filters.eq("_id", new ObjectId(dog.getId())),
                Updates.set("status", "Udomljen"));
        if (res.getMatchedCount() == 0) {
            throw new IllegalStateException("Pas više ne postoji u bazi.");
        }
        logger.log("UDOMLJAVANJE: " + dog.getName() + " [id=" + dog.getId() + "]");
    }

    private static Dog fromDocument(Document d) {
        return new Dog(
                d.getObjectId("_id").toHexString(),
                d.getString("ime"),
                d.getInteger("dob"),
                d.getString("pasmina"),
                d.getString("status"),
                d.getString("velicina"));
    }
}
