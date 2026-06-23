package com.petshop;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnection {
    private static MongoClient mongoClient;
    private static MongoDatabase database;

    private static final String URI = "mongodb://localhost:27017";
    private static final String DB_NAME = "petshop";

    public static MongoDatabase getDatabase() {
        if (database == null) {
            mongoClient = MongoClients.create(URI);
            database = mongoClient.getDatabase(DB_NAME);
            System.out.println("[INFO] Conectado ao MongoDB: " + DB_NAME);
        }
        return database;
    }

    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("[INFO] Conexão encerrada.");
        }
    }
}
