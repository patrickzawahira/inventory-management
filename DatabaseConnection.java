import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class DatabaseConnection {
    private static MongoClient mongoClient = null;
    private static MongoDatabase database = null;

    public static MongoCollection<Document> getCollection() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create("mongodb://localhost:27017");
            database = mongoClient.getDatabase("InventoryDB");
        }
        return database.getCollection("Products");
    }
}