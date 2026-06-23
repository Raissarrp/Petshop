package com.petshop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.petshop.MongoConnection;
import com.petshop.model.Animal;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mongodb.client.model.Aggregates.*;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Projections.*;
import static com.mongodb.client.model.Sorts.*;


public class AnimalRepository {

    private final MongoCollection<Document> collection;

    public AnimalRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("animais");
    }

    // ============================================================
    // CRUD - CREATE
    // ============================================================
    public String inserir(Animal animal) {
        try {
            Document doc = animal.toDocument();
            InsertOneResult result = collection.insertOne(doc);
            return result.getInsertedId().asObjectId().getValue().toHexString();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao inserir animal: " + e.getMessage(), e);
        }
    }

    // ============================================================
    // CRUD - READ
    // ============================================================
    public List<Animal> listarTodos() {
        List<Animal> lista = new ArrayList<>();
        collection.find().sort(ascending("nome"))
                  .forEach(doc -> lista.add(Animal.fromDocument(doc)));
        return lista;
    }

    public Animal buscarPorId(String id) {
        try {
            Document doc = collection.find(eq("_id", new ObjectId(id))).first();
            return doc != null ? Animal.fromDocument(doc) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public List<Animal> buscarPorEspecie(String especie) {
        List<Animal> lista = new ArrayList<>();
        collection.find(eq("especie", especie))
                  .forEach(doc -> lista.add(Animal.fromDocument(doc)));
        return lista;
    }

    // ============================================================
    // CRUD - UPDATE
    // ============================================================
    public boolean atualizarPeso(String id, double novoPeso) {
        UpdateResult result = collection.updateOne(
            eq("_id", new ObjectId(id)),
            Updates.set("peso", novoPeso)
        );
        return result.getModifiedCount() > 0;
    }

    public boolean atualizarStatus(String id, String novoStatus) {
        UpdateResult result = collection.updateOne(
            eq("_id", new ObjectId(id)),
            Updates.set("status", novoStatus)
        );
        return result.getModifiedCount() > 0;
    }

    public boolean atualizarCampos(String id, Document camposAtualizados) {
        UpdateResult result = collection.updateOne(
            eq("_id", new ObjectId(id)),
            new Document("$set", camposAtualizados)
        );
        return result.getModifiedCount() > 0;
    }

    // ============================================================
    // CRUD - DELETE
    // ============================================================
    public boolean removerPorId(String id) {
        try {
            DeleteResult result = collection.deleteOne(eq("_id", new ObjectId(id)));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    // ============================================================
    // CONSULTAS COMPARAÇÃO ($gt, $lt, $gte, $lte, $in, $ne)
    // ============================================================
    public List<Document> animaisComPesoMaiorQue(double pesoMinimo) {
        List<Document> lista = new ArrayList<>();
        collection.find(gt("peso", pesoMinimo))
                  .projection(fields(include("nome", "especie", "peso"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> animaisComIdadeMenorQue(int idadeMaxima) {
        List<Document> lista = new ArrayList<>();
        collection.find(lt("idade", idadeMaxima))
                  .projection(fields(include("nome", "especie", "idade"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> animaisComPesoEntre(double min, double max) {
        List<Document> lista = new ArrayList<>();
        Bson filtro = and(gte("peso", min), lte("peso", max));
        collection.find(filtro)
                  .projection(fields(include("nome", "especie", "peso"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> animaisDasEspecies(List<String> especies) {
        List<Document> lista = new ArrayList<>();
        collection.find(in("especie", especies))
                  .projection(fields(include("nome", "especie", "raca"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> animaisQueNaoSao(String especie) {
        List<Document> lista = new ArrayList<>();
        collection.find(ne("especie", especie))
                  .projection(fields(include("nome", "especie"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    // ============================================================
    // CONSULTAS LÓGICAS ($and, $or, $nor, $not)
    // ============================================================
    public List<Document> cacherrrosCastrados() {
        List<Document> lista = new ArrayList<>();
        Bson filtro = and(eq("especie", "cachorro"), eq("castrado", true));
        collection.find(filtro)
                  .projection(fields(include("nome", "raca", "castrado"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> gatosOuPesoPequeno(double pesoMax) {
        List<Document> lista = new ArrayList<>();
        Bson filtro = or(eq("especie", "gato"), lt("peso", pesoMax));
        collection.find(filtro)
                  .projection(fields(include("nome", "especie", "peso"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> semCachorroNemGato() {
        List<Document> lista = new ArrayList<>();
        Bson filtro = nor(eq("especie", "cachorro"), eq("especie", "gato"));
        collection.find(filtro)
                  .projection(fields(include("nome", "especie"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    public List<Document> animaisNaoCastrados() {
        List<Document> lista = new ArrayList<>();
        Bson filtro = not(eq("castrado", true));
        collection.find(filtro)
                  .projection(fields(include("nome", "especie", "castrado"), excludeId()))
                  .forEach(lista::add);
        return lista;
    }

    // ============================================================
    // AGGREGATION PIPELINE - Relatórios
    // ============================================================
    public List<Document> relatorio1_EspeciePorStatus() {
        // $match + $group: Quantidade e peso médio por espécie (ativos)
        List<Document> resultado = new ArrayList<>();
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("status", "ativo")),
            new Document("$group", new Document("_id", "$especie")
                .append("total_animais", new Document("$sum", 1))
                .append("peso_medio", new Document("$avg", "$peso"))
                .append("idade_media", new Document("$avg", "$idade"))
            ),
            new Document("$sort", new Document("total_animais", -1))
        );
        collection.aggregate(pipeline).forEach(resultado::add);
        return resultado;
    }

    public List<Document> relatorio2_AnimaisComTutores() {
        // $lookup: Animais com dados do tutor
        List<Document> resultado = new ArrayList<>();
        MongoDatabase db = MongoConnection.getDatabase();
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("status", "ativo")),
            new Document("$lookup", new Document("from", "tutores")
                .append("localField", "tutor_id")
                .append("foreignField", "_id")
                .append("as", "tutor")
            ),
            new Document("$unwind", "$tutor"),
            new Document("$project", new Document("nome_animal", "$nome")
                .append("especie", 1)
                .append("nome_tutor", "$tutor.nome")
                .append("email_tutor", "$tutor.email")
                .append("_id", 0)
            )
        );
        db.getCollection("animais").aggregate(pipeline).forEach(resultado::add);
        return resultado;
    }

    public List<Document> relatorio3_VacinasPorAnimal() {
        // $unwind + $group: Contagem de vacinas por animal
        List<Document> resultado = new ArrayList<>();
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("vacinas", new Document("$ne", new ArrayList<>()))),
            new Document("$unwind", "$vacinas"),
            new Document("$group", new Document("_id", "$nome")
                .append("especie", new Document("$first", "$especie"))
                .append("total_vacinas", new Document("$sum", 1))
                .append("vacinas_aplicadas", new Document("$push", "$vacinas.nome"))
            ),
            new Document("$sort", new Document("total_vacinas", -1))
        );
        collection.aggregate(pipeline).forEach(resultado::add);
        return resultado;
    }

    // ============================================================
    // SISTEMA DE RECOMENDAÇÃO
    // ============================================================
    public List<Document> recomendarProdutos(String animalId) {
        Animal animal = buscarPorId(animalId);
        if (animal == null || animal.getInteresses() == null) return List.of();

        List<Document> resultado = new ArrayList<>();
        MongoDatabase db = MongoConnection.getDatabase();

        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document()
                .append("especie_alvo", animal.getEspecie())
                .append("tags", new Document("$in", animal.getInteresses()))
            ),
            new Document("$addFields", new Document("relevancia",
                new Document("$size",
                    new Document("$setIntersection",
                        Arrays.asList("$tags", animal.getInteresses())
                    )
                )
            )),
            new Document("$sort", new Document("relevancia", -1)),
            new Document("$limit", 5),
            new Document("$project", new Document("nome", 1)
                .append("categoria", 1)
                .append("preco", 1)
                .append("relevancia", 1)
                .append("_id", 0)
            )
        );

        db.getCollection("produtos").aggregate(pipeline).forEach(resultado::add);
        return resultado;
    }

    public long contarPorEspecie(String especie) {
        return collection.countDocuments(eq("especie", especie));
    }

    public long contarTotal() {
        return collection.countDocuments();
    }
}
