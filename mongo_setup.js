// ============================================================
// PETSHOP - Script de Configuração MongoDB
// Coleções: animais, tutores, produtos, consultas
// ============================================================

use petshop;

// ============================================================
// 1. VALIDAÇÃO DE ESQUEMA - Coleção: animais (coleção principal)
// ============================================================
db.createCollection("animais", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["nome", "especie", "raca", "idade", "peso", "tutor_id", "status"],
      properties: {
        nome: {
          bsonType: "string",
          description: "Nome do animal - obrigatório"
        },
        especie: {
          bsonType: "string",
          enum: ["cachorro", "gato", "ave", "roedor", "reptil", "peixe"],
          description: "Espécie do animal - deve ser um dos valores permitidos"
        },
        raca: {
          bsonType: "string",
          description: "Raça do animal - obrigatório"
        },
        idade: {
          bsonType: "int",
          minimum: 0,
          maximum: 30,
          description: "Idade em anos - entre 0 e 30"
        },
        peso: {
          bsonType: "double",
          minimum: 0.1,
          maximum: 150.0,
          description: "Peso em kg - entre 0.1 e 150"
        },
        tutor_id: {
          bsonType: "objectId",
          description: "Referência ao tutor - obrigatório"
        },
        status: {
          bsonType: "string",
          enum: ["ativo", "inativo", "adotado"],
          description: "Status do animal no petshop"
        },
        vacinas: {
          bsonType: "array",
          description: "Array de vacinas (subdocumentos embutidos)",
          items: {
            bsonType: "object",
            required: ["nome", "data_aplicacao"],
            properties: {
              nome: { bsonType: "string" },
              data_aplicacao: { bsonType: "date" },
              proxima_dose: { bsonType: "date" }
            }
          }
        },
        interesses: {
          bsonType: "array",
          description: "Interesses do animal para sistema de recomendação",
          items: { bsonType: "string" }
        }
      }
    }
  },
  validationAction: "error",
  validationLevel: "strict"
});

// ============================================================
// 2. INSERÇÃO DE DADOS - Tutores (mínimo 5)
// ============================================================
const tutores = [
  {
    nome: "Ana Paula Ferreira",
    cpf: "123.456.789-00",
    email: "ana.paula@email.com",
    telefone: "(11) 98765-4321",
    endereco: { rua: "Rua das Flores", numero: "45", bairro: "Jardim América", cidade: "São Paulo", cep: "01310-100" },
    historico_compras: ["ração premium", "brinquedos", "shampoo"],
    data_cadastro: new Date("2022-03-15")
  },
  {
    nome: "Carlos Eduardo Lima",
    cpf: "987.654.321-00",
    email: "carlos.lima@email.com",
    telefone: "(11) 91234-5678",
    endereco: { rua: "Av. Paulista", numero: "1200", bairro: "Bela Vista", cidade: "São Paulo", cep: "01310-200" },
    historico_compras: ["ração gato", "areia", "antipulgas"],
    data_cadastro: new Date("2021-07-20")
  },
  {
    nome: "Mariana Souza Costa",
    cpf: "456.789.123-00",
    email: "mariana.costa@email.com",
    telefone: "(11) 99876-5432",
    endereco: { rua: "Rua Augusta", numero: "800", bairro: "Consolação", cidade: "São Paulo", cep: "01305-100" },
    historico_compras: ["sementes", "gaiola", "vitaminas ave"],
    data_cadastro: new Date("2023-01-10")
  },
  {
    nome: "Roberto Alves Neto",
    cpf: "321.654.987-00",
    email: "roberto.neto@email.com",
    telefone: "(11) 97654-3210",
    endereco: { rua: "Rua Oscar Freire", numero: "200", bairro: "Cerqueira César", cidade: "São Paulo", cep: "01426-001" },
    historico_compras: ["ração cachorro", "coleira", "vermifugo"],
    data_cadastro: new Date("2020-11-05")
  },
  {
    nome: "Juliana Mendes Rocha",
    cpf: "654.321.098-00",
    email: "juliana.rocha@email.com",
    telefone: "(11) 95432-1098",
    endereco: { rua: "Rua Haddock Lobo", numero: "595", bairro: "Cerqueira César", cidade: "São Paulo", cep: "01414-001" },
    historico_compras: ["aquário", "ração peixe", "filtro"],
    data_cadastro: new Date("2022-08-22")
  },
  {
    nome: "Fernando Gomes Silva",
    cpf: "789.012.345-00",
    email: "fernando.silva@email.com",
    telefone: "(11) 93210-9876",
    endereco: { rua: "Al. Santos", numero: "1000", bairro: "Jardins", cidade: "São Paulo", cep: "01419-001" },
    historico_compras: ["ração premium", "cama ortopédica", "brinquedos"],
    data_cadastro: new Date("2023-05-30")
  }
];

const tutoresResult = db.tutores.insertMany(tutores);
const tIds = Object.values(tutoresResult.insertedIds);

// ============================================================
// 3. INSERÇÃO DE DADOS - Animais (mínimo 15)
// ============================================================
db.animais.insertMany([
  {
    nome: "Rex", especie: "cachorro", raca: "Golden Retriever", idade: NumberInt(3),
    peso: 28.5, cor: "dourado", sexo: "M", castrado: true,
    tutor_id: tIds[0], status: "ativo",
    interesses: ["brinquedos", "banho", "adestramento", "ração premium"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2023-01-10"), proxima_dose: new Date("2024-01-10") },
      { nome: "Antirrábica", data_aplicacao: new Date("2023-03-15"), proxima_dose: new Date("2024-03-15") }
    ]
  },
  {
    nome: "Mimi", especie: "gato", raca: "Persa", idade: NumberInt(5),
    peso: 4.2, cor: "branco", sexo: "F", castrado: true,
    tutor_id: tIds[1], status: "ativo",
    interesses: ["arranhador", "ração gato", "brinquedos"],
    vacinas: [
      { nome: "V4 Felina", data_aplicacao: new Date("2023-02-20"), proxima_dose: new Date("2024-02-20") }
    ]
  },
  {
    nome: "Tweety", especie: "ave", raca: "Canário", idade: NumberInt(2),
    peso: 0.02, cor: "amarelo", sexo: "M", castrado: false,
    tutor_id: tIds[2], status: "ativo",
    interesses: ["sementes", "vitaminas ave", "gaiola"],
    vacinas: []
  },
  {
    nome: "Bolinha", especie: "cachorro", raca: "Bulldog Francês", idade: NumberInt(1),
    peso: 8.0, cor: "tigrado", sexo: "M", castrado: false,
    tutor_id: tIds[3], status: "ativo",
    interesses: ["brinquedos", "ração premium", "petiscos"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2023-06-01"), proxima_dose: new Date("2024-06-01") }
    ]
  },
  {
    nome: "Nemo", especie: "peixe", raca: "Peixe-palhaço", idade: NumberInt(1),
    peso: 0.05, cor: "laranja e branco", sexo: "M", castrado: false,
    tutor_id: tIds[4], status: "ativo",
    interesses: ["ração peixe", "aquário", "decoração aquática"],
    vacinas: []
  },
  {
    nome: "Luna", especie: "cachorro", raca: "Labrador", idade: NumberInt(4),
    peso: 25.0, cor: "preto", sexo: "F", castrado: true,
    tutor_id: tIds[5], status: "ativo",
    interesses: ["ração premium", "brinquedos", "adestramento"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2022-11-20"), proxima_dose: new Date("2023-11-20") },
      { nome: "Antirrábica", data_aplicacao: new Date("2022-12-05"), proxima_dose: new Date("2023-12-05") },
      { nome: "Gripe Canina", data_aplicacao: new Date("2023-01-15"), proxima_dose: new Date("2024-01-15") }
    ]
  },
  {
    nome: "Fofinho", especie: "roedor", raca: "Hamster Sírio", idade: NumberInt(1),
    peso: 0.15, cor: "marrom e branco", sexo: "M", castrado: false,
    tutor_id: tIds[0], status: "ativo",
    interesses: ["roedores", "gaiola", "brinquedos roedor"],
    vacinas: []
  },
  {
    nome: "Princesa", especie: "gato", raca: "Siamês", idade: NumberInt(7),
    peso: 3.8, cor: "bege e marrom", sexo: "F", castrado: true,
    tutor_id: tIds[1], status: "ativo",
    interesses: ["ração gato", "arranhador", "antipulgas"],
    vacinas: [
      { nome: "V4 Felina", data_aplicacao: new Date("2022-09-10"), proxima_dose: new Date("2023-09-10") },
      { nome: "Raiva Felina", data_aplicacao: new Date("2022-10-01"), proxima_dose: new Date("2023-10-01") }
    ]
  },
  {
    nome: "Thor", especie: "cachorro", raca: "Pastor Alemão", idade: NumberInt(2),
    peso: 32.0, cor: "preto e marrom", sexo: "M", castrado: false,
    tutor_id: tIds[3], status: "ativo",
    interesses: ["adestramento", "brinquedos", "ração premium"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2023-04-12"), proxima_dose: new Date("2024-04-12") }
    ]
  },
  {
    nome: "Periquito", especie: "ave", raca: "Periquito Australiano", idade: NumberInt(3),
    peso: 0.03, cor: "verde", sexo: "F", castrado: false,
    tutor_id: tIds[2], status: "ativo",
    interesses: ["sementes", "brinquedos ave", "vitaminas ave"],
    vacinas: []
  },
  {
    nome: "Max", especie: "cachorro", raca: "Poodle", idade: NumberInt(6),
    peso: 5.5, cor: "branco", sexo: "M", castrado: true,
    tutor_id: tIds[5], status: "ativo",
    interesses: ["banho", "tosa", "brinquedos", "ração premium"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2021-07-10"), proxima_dose: new Date("2022-07-10") },
      { nome: "Antirrábica", data_aplicacao: new Date("2021-08-01"), proxima_dose: new Date("2022-08-01") }
    ]
  },
  {
    nome: "Garfield", especie: "gato", raca: "Maine Coon", idade: NumberInt(4),
    peso: 6.5, cor: "laranja listrado", sexo: "M", castrado: true,
    tutor_id: tIds[0], status: "ativo",
    interesses: ["ração premium gato", "arranhador", "cama"],
    vacinas: [
      { nome: "V4 Felina", data_aplicacao: new Date("2022-05-20"), proxima_dose: new Date("2023-05-20") }
    ]
  },
  {
    nome: "Iggy", especie: "reptil", raca: "Iguana Verde", idade: NumberInt(2),
    peso: 1.2, cor: "verde", sexo: "M", castrado: false,
    tutor_id: tIds[4], status: "ativo",
    interesses: ["terrario", "lampada uv", "ração reptil"],
    vacinas: []
  },
  {
    nome: "Bela", especie: "cachorro", raca: "Shih Tzu", idade: NumberInt(3),
    peso: 4.8, cor: "branco e marrom", sexo: "F", castrado: true,
    tutor_id: tIds[1], status: "ativo",
    interesses: ["banho", "tosa", "ração pequeno porte", "brinquedos"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2023-02-28"), proxima_dose: new Date("2024-02-28") },
      { nome: "Antirrábica", data_aplicacao: new Date("2023-03-20"), proxima_dose: new Date("2024-03-20") }
    ]
  },
  {
    nome: "Pipoca", especie: "roedor", raca: "Porquinho da Índia", idade: NumberInt(1),
    peso: 0.8, cor: "tricolor", sexo: "F", castrado: false,
    tutor_id: tIds[2], status: "ativo",
    interesses: ["roedores", "feno", "brinquedos roedor"],
    vacinas: []
  },
  {
    nome: "Zeus", especie: "cachorro", raca: "Rottweiler", idade: NumberInt(5),
    peso: 45.0, cor: "preto e marrom", sexo: "M", castrado: false,
    tutor_id: tIds[3], status: "inativo",
    interesses: ["ração grande porte", "coleira", "adestramento"],
    vacinas: [
      { nome: "V8", data_aplicacao: new Date("2020-03-10"), proxima_dose: new Date("2021-03-10") }
    ]
  },
  {
    nome: "Kitty", especie: "gato", raca: "Ragdoll", idade: NumberInt(2),
    peso: 5.0, cor: "azul point", sexo: "F", castrado: false,
    tutor_id: tIds[5], status: "ativo",
    interesses: ["brinquedos", "ração gato", "arranhador"],
    vacinas: []
  }
]);

// ============================================================
// 4. INSERÇÃO DE DADOS - Produtos (mínimo 5)
// ============================================================
db.produtos.insertMany([
  {
    nome: "Ração Premium Adulto Golden", categoria: "alimentacao", preco: 189.90,
    marca: "Royal Canin", especie_alvo: ["cachorro"],
    peso_kg: 15.0, estoque: 45, descricao: "Ração para cães adultos de raças grandes",
    tags: ["ração premium", "cão adulto", "raças grandes"]
  },
  {
    nome: "Ração Premium Gato Indoor", categoria: "alimentacao", preco: 129.90,
    marca: "Royal Canin", especie_alvo: ["gato"],
    peso_kg: 4.0, estoque: 30, descricao: "Ração para gatos adultos de interior",
    tags: ["ração gato", "gato indoor", "ração premium gato"]
  },
  {
    nome: "Shampoo Hipoalergênico", categoria: "higiene", preco: 45.00,
    marca: "Pet Society", especie_alvo: ["cachorro", "gato"],
    volume_ml: 500, estoque: 60, descricao: "Shampoo neutro para peles sensíveis",
    tags: ["banho", "shampoo", "higiene"]
  },
  {
    nome: "Arranhador Torre Premium", categoria: "acessorios", preco: 199.00,
    marca: "PetFlex", especie_alvo: ["gato"],
    estoque: 12, descricao: "Torre arranhador com múltiplos níveis",
    tags: ["arranhador", "brinquedos", "gato"]
  },
  {
    nome: "Brinquedo Kong Recheável", categoria: "brinquedos", preco: 79.90,
    marca: "Kong", especie_alvo: ["cachorro"],
    estoque: 25, descricao: "Brinquedo interativo para cães",
    tags: ["brinquedos", "adestramento", "interativo"]
  },
  {
    nome: "Sementes Mix para Aves", categoria: "alimentacao", preco: 25.00,
    marca: "Mel de Aves", especie_alvo: ["ave"],
    peso_kg: 1.0, estoque: 80, descricao: "Mix de sementes nutritivas para aves",
    tags: ["sementes", "ave", "alimentação"]
  },
  {
    nome: "Antipulgas Frontline Plus", categoria: "saude", preco: 89.90,
    marca: "Frontline", especie_alvo: ["cachorro", "gato"],
    quantidade: 3, estoque: 40, descricao: "Antipulgas e carrapatos pipeta",
    tags: ["antipulgas", "saúde", "parasitas"]
  },
  {
    nome: "Ração Peixe Tropical", categoria: "alimentacao", preco: 18.90,
    marca: "Tetra", especie_alvo: ["peixe"],
    peso_kg: 0.1, estoque: 55, descricao: "Ração para peixes tropicais",
    tags: ["ração peixe", "aquário", "tropical"]
  },
  {
    nome: "Cama Ortopédica G", categoria: "conforto", preco: 299.00,
    marca: "PetDream", especie_alvo: ["cachorro"],
    estoque: 8, descricao: "Cama ortopédica para cães grandes",
    tags: ["cama", "conforto", "cão grande"]
  },
  {
    nome: "Vitaminas para Aves", categoria: "saude", preco: 32.00,
    marca: "Avizinhos", especie_alvo: ["ave"],
    volume_ml: 100, estoque: 35, descricao: "Suplemento vitamínico para aves",
    tags: ["vitaminas ave", "saúde", "suplemento"]
  }
]);

// ============================================================
// 5. INSERÇÃO DE DADOS - Consultas (mínimo 5)
// ============================================================
const animaisIds = db.animais.find({}, {_id: 1}).toArray().map(a => a._id);

db.consultas.insertMany([
  {
    animal_id: animaisIds[0],
    data: new Date("2024-01-15"),
    tipo: "rotina",
    veterinario: "Dr. Paulo Saraiva",
    diagnostico: "Animal saudável",
    tratamento: "Vacinação V8 em dia",
    valor: 150.00,
    produtos_recomendados: ["antipulgas", "ração premium"]
  },
  {
    animal_id: animaisIds[1],
    data: new Date("2024-02-20"),
    tipo: "emergencia",
    veterinario: "Dra. Sofia Mendes",
    diagnostico: "Infecção urinária",
    tratamento: "Antibiótico 10 dias",
    valor: 320.00,
    produtos_recomendados: ["ração gato", "suplemento urinário"]
  },
  {
    animal_id: animaisIds[5],
    data: new Date("2024-01-28"),
    tipo: "retorno",
    veterinario: "Dr. Paulo Saraiva",
    diagnostico: "Displasia leve",
    tratamento: "Fisioterapia recomendada",
    valor: 200.00,
    produtos_recomendados: ["cama ortopédica", "suplemento articular"]
  },
  {
    animal_id: animaisIds[8],
    data: new Date("2024-03-05"),
    tipo: "rotina",
    veterinario: "Dra. Sofia Mendes",
    diagnostico: "Saudável",
    tratamento: "Vermifugação",
    valor: 120.00,
    produtos_recomendados: ["ração premium", "brinquedos"]
  },
  {
    animal_id: animaisIds[10],
    data: new Date("2024-02-14"),
    tipo: "estetica",
    veterinario: "Técnica Ana Clara",
    diagnostico: "Tosa e banho",
    tratamento: "Tosa na tesoura padrão poodle",
    valor: 180.00,
    produtos_recomendados: ["shampoo", "tosa"]
  },
  {
    animal_id: animaisIds[0],
    data: new Date("2024-03-20"),
    tipo: "rotina",
    veterinario: "Dr. Paulo Saraiva",
    diagnostico: "Sobrepeso leve",
    tratamento: "Dieta controlada",
    valor: 150.00,
    produtos_recomendados: ["ração light", "brinquedos interativos"]
  }
]);

print("=== BANCO DE DADOS PETSHOP CONFIGURADO COM SUCESSO ===");
print("Tutores: " + db.tutores.countDocuments());
print("Animais: " + db.animais.countDocuments());
print("Produtos: " + db.produtos.countDocuments());
print("Consultas: " + db.consultas.countDocuments());

// ============================================================
// 6. CONSULTAS AVANÇADAS - Operadores de Comparação
// ============================================================
print("\n--- CONSULTAS DE COMPARAÇÃO ---");

// C1: $gt - animais com peso maior que 10kg
print("\nC1 - Animais com peso > 10kg:");
db.animais.find({ peso: { $gt: 10 } }, { nome: 1, especie: 1, peso: 1 }).forEach(printjson);

// C2: $lt - animais com menos de 2 anos
print("\nC2 - Animais com idade < 2 anos:");
db.animais.find({ idade: { $lt: 2 } }, { nome: 1, especie: 1, idade: 1 }).forEach(printjson);

// C3: $gte - produtos com preço >= 100
print("\nC3 - Produtos com preço >= R$100:");
db.produtos.find({ preco: { $gte: 100 } }, { nome: 1, preco: 1, categoria: 1 }).forEach(printjson);

// C4: $lte - animais com peso <= 1kg
print("\nC4 - Animais com peso <= 1kg:");
db.animais.find({ peso: { $lte: 1 } }, { nome: 1, especie: 1, peso: 1 }).forEach(printjson);

// C5: $in - animais das espécies gato ou ave
print("\nC5 - Animais das espécies gato ou ave:");
db.animais.find({ especie: { $in: ["gato", "ave"] } }, { nome: 1, especie: 1, raca: 1 }).forEach(printjson);

// C6: $ne - animais que não são cachorros
print("\nC6 - Animais que não são cachorros:");
db.animais.find({ especie: { $ne: "cachorro" } }, { nome: 1, especie: 1 }).forEach(printjson);

// ============================================================
// 7. CONSULTAS AVANÇADAS - Operadores Lógicos
// ============================================================
print("\n--- CONSULTAS LÓGICAS ---");

// L1: $and - cachorro castrado
print("\nL1 - Cachorros castrados:");
db.animais.find({ $and: [{ especie: "cachorro" }, { castrado: true }] }, { nome: 1, raca: 1, castrado: 1 }).forEach(printjson);

// L2: $or - gato ou peso < 0.1
print("\nL2 - Gato OU peso menor que 0.1kg:");
db.animais.find({ $or: [{ especie: "gato" }, { peso: { $lt: 0.1 } }] }, { nome: 1, especie: 1, peso: 1 }).forEach(printjson);

// L3: $nor - nem cachorro nem gato
print("\nL3 - Nem cachorro nem gato:");
db.animais.find({ $nor: [{ especie: "cachorro" }, { especie: "gato" }] }, { nome: 1, especie: 1 }).forEach(printjson);

// L4: $not - animais não castrados
print("\nL4 - Animais NÃO castrados:");
db.animais.find({ castrado: { $not: { $eq: true } } }, { nome: 1, especie: 1, castrado: 1 }).forEach(printjson);

// L5: $and com faixa de preço
print("\nL5 - Produtos entre R$50 e R$200:");
db.produtos.find({ $and: [{ preco: { $gte: 50 } }, { preco: { $lte: 200 } }] }, { nome: 1, preco: 1 }).forEach(printjson);

// L6: $or com status
print("\nL6 - Animais ativos com peso > 20kg OU cachorros jovens (< 2 anos):");
db.animais.find({
  $or: [
    { $and: [{ status: "ativo" }, { peso: { $gt: 20 } }] },
    { $and: [{ especie: "cachorro" }, { idade: { $lt: 2 } }] }
  ]
}, { nome: 1, especie: 1, peso: 1, idade: 1 }).forEach(printjson);

// ============================================================
// 8. AGGREGATION PIPELINE - Relatórios
// ============================================================
print("\n--- RELATÓRIO 1: Quantidade e peso médio por espécie ($match + $group) ---");
db.animais.aggregate([
  { $match: { status: "ativo" } },
  {
    $group: {
      _id: "$especie",
      total_animais: { $sum: 1 },
      peso_medio: { $avg: "$peso" },
      idade_media: { $avg: "$idade" }
    }
  },
  { $sort: { total_animais: -1 } }
]).forEach(printjson);

print("\n--- RELATÓRIO 2: Animais com dados do tutor ($lookup) ---");
db.animais.aggregate([
  { $match: { status: "ativo" } },
  {
    $lookup: {
      from: "tutores",
      localField: "tutor_id",
      foreignField: "_id",
      as: "tutor"
    }
  },
  { $unwind: "$tutor" },
  {
    $project: {
      nome_animal: "$nome",
      especie: 1,
      nome_tutor: "$tutor.nome",
      email_tutor: "$tutor.email"
    }
  }
]).forEach(printjson);

print("\n--- RELATÓRIO 3: Contagem de vacinas por animal ($unwind + $group) ---");
db.animais.aggregate([
  { $match: { vacinas: { $ne: [] } } },
  { $unwind: "$vacinas" },
  {
    $group: {
      _id: "$nome",
      especie: { $first: "$especie" },
      total_vacinas: { $sum: 1 },
      vacinas_aplicadas: { $push: "$vacinas.nome" }
    }
  },
  { $sort: { total_vacinas: -1 } }
]).forEach(printjson);

// ============================================================
// 9. SISTEMA DE RECOMENDAÇÃO
// ============================================================
print("\n--- SISTEMA DE RECOMENDAÇÃO ---");

function recomendarProdutos(nomeAnimal) {
  const animal = db.animais.findOne({ nome: nomeAnimal });
  if (!animal) { print("Animal não encontrado"); return; }
  
  print("Animal: " + animal.nome + " (" + animal.especie + ")");
  print("Interesses: " + animal.interesses);
  
  const recomendacoes = db.produtos.aggregate([
    {
      $match: {
        $and: [
          { especie_alvo: animal.especie },
          { tags: { $in: animal.interesses } }
        ]
      }
    },
    {
      $addFields: {
        relevancia: {
          $size: {
            $setIntersection: ["$tags", animal.interesses]
          }
        }
      }
    },
    { $sort: { relevancia: -1 } },
    { $limit: 5 },
    { $project: { nome: 1, categoria: 1, preco: 1, relevancia: 1 } }
  ]).toArray();

  print("Produtos recomendados para " + animal.nome + ":");
  recomendacoes.forEach(printjson);
}

recomendarProdutos("Rex");
recomendarProdutos("Mimi");
