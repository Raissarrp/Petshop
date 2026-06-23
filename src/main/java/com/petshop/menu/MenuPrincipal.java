package com.petshop.menu;

import com.petshop.MongoConnection;
import com.petshop.model.Animal;
import com.petshop.repository.AnimalRepository;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;


public class MenuPrincipal {

    private final Scanner scanner = new Scanner(System.in);
    private final AnimalRepository repo = new AnimalRepository();

    public void exibir() {
        boolean rodando = true;
        while (rodando) {
            imprimirMenu();
            int opcao = lerInt("Opção");
            switch (opcao) {
                case 1  -> menuCrud();
                case 2  -> menuConsultas();
                case 3  -> menuRelatorios();
                case 4  -> menuRecomendacao();
                case 0  -> { rodando = false; MongoConnection.close(); }
                default -> System.out.println("[!] Opção inválida.");
            }
        }
    }

    // ============================================================
    // MENU CRUD
    // ============================================================
    private void menuCrud() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n╔══════════════════════════════╗");
            System.out.println("║       CRUD - ANIMAIS         ║");
            System.out.println("╠══════════════════════════════╣");
            System.out.println("║ 1. Inserir novo animal       ║");
            System.out.println("║ 2. Listar todos os animais   ║");
            System.out.println("║ 3. Buscar animal por ID      ║");
            System.out.println("║ 4. Atualizar peso            ║");
            System.out.println("║ 5. Atualizar status          ║");
            System.out.println("║ 6. Remover animal por ID     ║");
            System.out.println("║ 0. Voltar                    ║");
            System.out.println("╚══════════════════════════════╝");

            int opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> inserirAnimal();
                case 2 -> listarAnimais();
                case 3 -> buscarPorId();
                case 4 -> atualizarPeso();
                case 5 -> atualizarStatus();
                case 6 -> removerAnimal();
                case 0 -> voltar = true;
            }
        }
    }

    private void inserirAnimal() {
        System.out.println("\n=== INSERIR NOVO ANIMAL ===");
        System.out.print("Nome: "); String nome = scanner.nextLine();
        System.out.println("Espécie (cachorro/gato/ave/roedor/reptil/peixe): ");
        System.out.print("> "); String especie = scanner.nextLine();
        System.out.print("Raça: "); String raca = scanner.nextLine();
        int idade = lerInt("Idade (anos)");
        double peso = lerDouble("Peso (kg)");
        System.out.print("Cor: "); String cor = scanner.nextLine();
        System.out.print("Sexo (M/F): "); String sexo = scanner.nextLine();
        System.out.print("Castrado? (s/n): "); boolean castrado = scanner.nextLine().equalsIgnoreCase("s");
        System.out.print("ID do Tutor: "); String tutorIdStr = scanner.nextLine();

        try {
            Animal animal = new Animal(nome, especie, raca, idade, peso, cor, sexo, castrado,
                                       new ObjectId(tutorIdStr));
            animal.setInteresses(List.of(especie, "ração " + especie));
            String id = repo.inserir(animal);
            System.out.println("[✓] Animal inserido com ID: " + id);
        } catch (Exception e) {
            System.out.println("[✗] Erro: " + e.getMessage());
        }
    }

    private void listarAnimais() {
        System.out.println("\n=== LISTA DE ANIMAIS ===");
        List<Animal> animais = repo.listarTodos();
        if (animais.isEmpty()) {
            System.out.println("Nenhum animal cadastrado.");
            return;
        }
        System.out.printf("%-24s %-10s %-18s %4s %6s%n",
                          "ID", "Nome", "Espécie/Raça", "Idade", "Peso");
        System.out.println("-".repeat(70));
        for (Animal a : animais) {
            System.out.printf("%-24s %-10s %-18s %4d %6.1f%n",
                a.getId().toHexString(), a.getNome(),
                a.getEspecie() + "/" + a.getRaca(),
                a.getIdade(), a.getPeso());
        }
        System.out.println("Total: " + animais.size() + " animais.");
    }

    private void buscarPorId() {
        System.out.print("\nID do animal: ");
        String id = scanner.nextLine().trim();
        Animal a = repo.buscarPorId(id);
        if (a != null) System.out.println(a);
        else System.out.println("[!] Animal não encontrado.");
    }

    private void atualizarPeso() {
        System.out.print("\nID do animal: ");
        String id = scanner.nextLine().trim();
        double novoPeso = lerDouble("Novo peso (kg)");
        boolean ok = repo.atualizarPeso(id, novoPeso);
        System.out.println(ok ? "[✓] Peso atualizado!" : "[✗] Animal não encontrado.");
    }

    private void atualizarStatus() {
        System.out.print("\nID do animal: ");
        String id = scanner.nextLine().trim();
        System.out.println("Novo status (ativo/inativo/adotado): ");
        System.out.print("> "); String novoStatus = scanner.nextLine().trim();
        boolean ok = repo.atualizarStatus(id, novoStatus);
        System.out.println(ok ? "[✓] Status atualizado!" : "[✗] Animal não encontrado.");
    }

    private void removerAnimal() {
        System.out.print("\nID do animal a remover: ");
        String id = scanner.nextLine().trim();
        System.out.print("Confirmar remoção? (s/n): ");
        if (scanner.nextLine().equalsIgnoreCase("s")) {
            boolean ok = repo.removerPorId(id);
            System.out.println(ok ? "[✓] Animal removido!" : "[✗] Animal não encontrado.");
        } else {
            System.out.println("[!] Operação cancelada.");
        }
    }

    // ============================================================
    // MENU CONSULTAS AVANÇADAS
    // ============================================================
    private void menuConsultas() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.println("║         CONSULTAS AVANÇADAS              ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ --- Comparação ---                       ║");
            System.out.println("║ 1. Animais com peso > X kg               ║");
            System.out.println("║ 2. Animais com idade < X anos            ║");
            System.out.println("║ 3. Animais com peso entre X e Y          ║");
            System.out.println("║ 4. Animais de espécies específicas ($in) ║");
            System.out.println("║ 5. Animais que NÃO são da espécie ($ne)  ║");
            System.out.println("║ --- Lógicos ---                          ║");
            System.out.println("║ 6. Cachorros castrados ($and)            ║");
            System.out.println("║ 7. Gatos OU animais leves ($or)          ║");
            System.out.println("║ 8. Excluir cachorro e gato ($nor)        ║");
            System.out.println("║ 9. Animais não castrados ($not)          ║");
            System.out.println("║ 0. Voltar                                ║");
            System.out.println("╚══════════════════════════════════════════╝");

            int opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> {
                    double p = lerDouble("Peso mínimo (kg)");
                    imprimirLista(repo.animaisComPesoMaiorQue(p));
                }
                case 2 -> {
                    int i = lerInt("Idade máxima (anos)");
                    imprimirLista(repo.animaisComIdadeMenorQue(i));
                }
                case 3 -> {
                    double min = lerDouble("Peso mínimo"); double max = lerDouble("Peso máximo");
                    imprimirLista(repo.animaisComPesoEntre(min, max));
                }
                case 4 -> {
                    System.out.print("Espécies (separadas por vírgula): ");
                    String[] esp = scanner.nextLine().split(",");
                    imprimirLista(repo.animaisDasEspecies(Arrays.stream(esp)
                            .map(String::trim).toList()));
                }
                case 5 -> {
                    System.out.print("Espécie a excluir: ");
                    imprimirLista(repo.animaisQueNaoSao(scanner.nextLine().trim()));
                }
                case 6 -> imprimirLista(repo.cacherrrosCastrados());
                case 7 -> {
                    double p = lerDouble("Peso máximo para 'leve'");
                    imprimirLista(repo.gatosOuPesoPequeno(p));
                }
                case 8 -> imprimirLista(repo.semCachorroNemGato());
                case 9 -> imprimirLista(repo.animaisNaoCastrados());
                case 0 -> voltar = true;
            }
        }
    }

    // ============================================================
    // MENU RELATÓRIOS (AGGREGATION)
    // ============================================================
    private void menuRelatorios() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.println("║         RELATÓRIOS - AGGREGATION         ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ 1. Por espécie: total e peso médio       ║");
            System.out.println("║    ($match + $group)                     ║");
            System.out.println("║ 2. Animais com dados do tutor            ║");
            System.out.println("║    ($lookup + $unwind)                   ║");
            System.out.println("║ 3. Contagem de vacinas por animal        ║");
            System.out.println("║    ($unwind + $group)                    ║");
            System.out.println("║ 0. Voltar                                ║");
            System.out.println("╚══════════════════════════════════════════╝");

            int opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> {
                    System.out.println("\n=== RELATÓRIO 1: Animais Ativos por Espécie ===");
                    System.out.printf("%-15s %8s %10s %10s%n",
                                      "Espécie", "Total", "Peso Médio", "Idade Méd.");
                    System.out.println("-".repeat(50));
                    for (Document d : repo.relatorio1_EspeciePorStatus()) {
                        System.out.printf("%-15s %8d %10.2f %10.1f%n",
                            d.getString("_id"),
                            d.getInteger("total_animais"),
                            d.getDouble("peso_medio"),
                            d.getDouble("idade_media"));
                    }
                }
                case 2 -> {
                    System.out.println("\n=== RELATÓRIO 2: Animais e seus Tutores ===");
                    System.out.printf("%-15s %-12s %-20s %-25s%n",
                                      "Nome", "Espécie", "Tutor", "E-mail");
                    System.out.println("-".repeat(75));
                    for (Document d : repo.relatorio2_AnimaisComTutores()) {
                        System.out.printf("%-15s %-12s %-20s %-25s%n",
                            d.getString("nome_animal"),
                            d.getString("especie"),
                            d.getString("nome_tutor"),
                            d.getString("email_tutor"));
                    }
                }
                case 3 -> {
                    System.out.println("\n=== RELATÓRIO 3: Vacinas por Animal ===");
                    System.out.printf("%-15s %-10s %8s  %-30s%n",
                                      "Animal", "Espécie", "Vacinas", "Vacinas Aplicadas");
                    System.out.println("-".repeat(70));
                    for (Document d : repo.relatorio3_VacinasPorAnimal()) {
                        System.out.printf("%-15s %-10s %8d  %-30s%n",
                            d.getString("_id"),
                            d.getString("especie"),
                            d.getInteger("total_vacinas"),
                            d.getList("vacinas_aplicadas", String.class));
                    }
                }
                case 0 -> voltar = true;
            }
        }
    }

    // ============================================================
    // MENU RECOMENDAÇÃO
    // ============================================================
    private void menuRecomendacao() {
        System.out.println("\n=== SISTEMA DE RECOMENDAÇÃO ===");
        System.out.println("Baseado nos interesses do animal, recomendamos produtos compatíveis.");
        System.out.print("ID do animal: ");
        String id = scanner.nextLine().trim();

        Animal animal = repo.buscarPorId(id);
        if (animal == null) { System.out.println("[!] Animal não encontrado."); return; }

        System.out.println("\nAnimal: " + animal.getNome() + " (" + animal.getEspecie() + ")");
        System.out.println("Interesses: " + animal.getInteresses());
        System.out.println("\nProdutos recomendados:");
        System.out.printf("%-30s %-15s %8s  %s%n", "Produto", "Categoria", "Preço", "Relevância");
        System.out.println("-".repeat(65));

        List<Document> recomendacoes = repo.recomendarProdutos(id);
        if (recomendacoes.isEmpty()) {
            System.out.println("Nenhum produto encontrado para os interesses deste animal.");
        } else {
            for (Document d : recomendacoes) {
                System.out.printf("%-30s %-15s R$%7.2f  %d pontos%n",
                    d.getString("nome"),
                    d.getString("categoria"),
                    d.getDouble("preco"),
                    d.getInteger("relevancia"));
            }
        }
    }

    // ============================================================
    // UTILITÁRIOS
    // ============================================================
    private void imprimirMenu() {
        long total = repo.contarTotal();
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║      PETSHOP - MENU PRINCIPAL    ║");
        System.out.printf( "║  Total de animais: %-13d║%n", total);
        System.out.println("╠══════════════════════════════════╣");
        System.out.println("║ 1. CRUD - Animais                ║");
        System.out.println("║ 2. Consultas Avançadas           ║");
        System.out.println("║ 3. Relatórios (Aggregation)      ║");
        System.out.println("║ 4. Sistema de Recomendação       ║");
        System.out.println("║ 0. Sair                          ║");
        System.out.println("╚══════════════════════════════════╝");
    }

    private void imprimirLista(List<Document> lista) {
        if (lista.isEmpty()) { System.out.println("[!] Nenhum resultado."); return; }
        System.out.println("\nResultados (" + lista.size() + "):");
        lista.forEach(d -> System.out.println("  " + d.toJson()));
    }

    private int lerInt(String label) {
        System.out.print(label + ": ");
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (Exception e) { return -1; }
    }

    private double lerDouble(String label) {
        System.out.print(label + ": ");
        try { return Double.parseDouble(scanner.nextLine().trim().replace(",", ".")); }
        catch (Exception e) { return 0.0; }
    }
}
