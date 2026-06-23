package com.petshop.model;

import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.List;

/**
 * Modelo da entidade principal: Animal
 */
public class Animal {
    private ObjectId id;
    private String nome;
    private String especie;
    private String raca;
    private int idade;
    private double peso;
    private String cor;
    private String sexo;
    private boolean castrado;
    private ObjectId tutorId;
    private String status;
    private List<String> interesses;
    private List<Document> vacinas;

    // ========== CONSTRUTORES ==========
    public Animal() {}

    public Animal(String nome, String especie, String raca, int idade, double peso,
                  String cor, String sexo, boolean castrado, ObjectId tutorId) {
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.idade = idade;
        this.peso = peso;
        this.cor = cor;
        this.sexo = sexo;
        this.castrado = castrado;
        this.tutorId = tutorId;
        this.status = "ativo";
    }

    // ========== CONVERSÃO BSON ==========
    public Document toDocument() {
        Document doc = new Document();
        doc.append("nome", nome)
           .append("especie", especie)
           .append("raca", raca)
           .append("idade", idade)
           .append("peso", peso)
           .append("cor", cor)
           .append("sexo", sexo)
           .append("castrado", castrado)
           .append("tutor_id", tutorId)
           .append("status", status != null ? status : "ativo")
           .append("interesses", interesses != null ? interesses : List.of())
           .append("vacinas", vacinas != null ? vacinas : List.of());
        return doc;
    }

    public static Animal fromDocument(Document doc) {
        Animal a = new Animal();
        a.id = doc.getObjectId("_id");
        a.nome = doc.getString("nome");
        a.especie = doc.getString("especie");
        a.raca = doc.getString("raca");
        a.idade = doc.getInteger("idade", 0);
        a.peso = doc.getDouble("peso") != null ? doc.getDouble("peso") : 0.0;
        a.cor = doc.getString("cor");
        a.sexo = doc.getString("sexo");
        a.castrado = doc.getBoolean("castrado", false);
        a.tutorId = doc.getObjectId("tutor_id");
        a.status = doc.getString("status");
        a.interesses = doc.getList("interesses", String.class);
        a.vacinas = doc.getList("vacinas", Document.class);
        return a;
    }

    @Override
    public String toString() {
        return String.format(
            "╔═══════════════════════════════════════\n" +
            "║ ID      : %s\n" +
            "║ Nome    : %s\n" +
            "║ Espécie : %s | Raça: %s\n" +
            "║ Idade   : %d anos | Peso: %.2f kg\n" +
            "║ Sexo    : %s | Castrado: %s\n" +
            "║ Status  : %s\n" +
            "╚═══════════════════════════════════════",
            id, nome, especie, raca, idade, peso,
            sexo, castrado ? "Sim" : "Não", status
        );
    }

    // ========== GETTERS & SETTERS ==========
    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getRaca() { return raca; }
    public void setRaca(String raca) { this.raca = raca; }
    public int getIdade() { return idade; }
    public void setIdade(int idade) { this.idade = idade; }
    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public boolean isCastrado() { return castrado; }
    public void setCastrado(boolean castrado) { this.castrado = castrado; }
    public ObjectId getTutorId() { return tutorId; }
    public void setTutorId(ObjectId tutorId) { this.tutorId = tutorId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<String> getInteresses() { return interesses; }
    public void setInteresses(List<String> interesses) { this.interesses = interesses; }
    public List<Document> getVacinas() { return vacinas; }
    public void setVacinas(List<Document> vacinas) { this.vacinas = vacinas; }
}
