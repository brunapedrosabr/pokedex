# 💾 Pokédex Full Stack — Atividade 04 (Spring Boot + MongoDB)

Continuação da **Atividade 03**: a Pokédex em React + Vite agora busca os dados em uma
**API REST feita com Spring Boot**, que guarda tudo no **MongoDB**. Os dados iniciais vêm do
`Script_Pokedex.sql` fornecido na atividade.

```text
Script_Pokedex.sql  ──(carga inicial)──▶  MongoDB  ◀──▶  Spring Boot (API REST)  ◀──▶  React + Vite
```

## 📸 Telas

| Pokédex | Cadastro |
| --- | --- |
| ![Tela principal](docs/home.png) | ![Cadastro de Pokémon](docs/cadastro.png) |

![Coleções no MongoDB Atlas](docs/atlas.png)

## 👥 Dupla

- Bruna Pedrosa Nunes
- Cesar Lacerda Lima

## 🧰 Tecnologias

| Parte    | Tecnologias |
| -------- | ----------- |
| Backend  | Java 17+ (compatível com Java 25), Spring Boot 4.2, Spring Web MVC, Spring Data MongoDB, Bean Validation, Maven |
| Banco    | MongoDB Atlas (ou MongoDB local) |
| Frontend | React 19, Vite, TypeScript, React Router, Tailwind CSS (da Atividade 03) |
| Extras   | PokéAPI (detalhes e imagens), Google Gemini (página "Equipe IA", opcional) |

## 📁 Organização

```text
pokedex/
├── Script_Pokedex.sql             # fonte dos dados (fornecido na atividade)
├── backend/                       # API REST — Spring Boot
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd            # Maven Wrapper (não precisa instalar o Maven)
│   ├── .env.example               # modelo das variáveis de ambiente
│   ├── requests.http              # exemplos de chamadas à API
│   └── src/main/java/br/pucminas/pokedex/
│       ├── controller/            # PokemonController, TypeController, TrainerController, TeamController
│       ├── service/               # regras de negócio (PokemonService, TrainerService, TypeService, TeamService)
│       ├── repository/            # interfaces do Spring Data MongoDB
│       ├── model/                 # documentos: Pokemon, Stats, PokemonType, Trainer
│       ├── dto/                   # corpos de requisição/resposta (PokemonRequest, ApiError...)
│       ├── seed/                  # leitura do Script_Pokedex.sql e carga inicial no MongoDB
│       ├── exception/             # erros da API em JSON
│       └── config/                # CORS
└── frontend/                      # Pokédex — React + Vite
    ├── package.json
    ├── vite.config.ts             # repassa /api para o backend (localhost:8080)
    └── src/
        ├── lib/api.ts             # chamadas à API REST
        ├── context/DataProvider.tsx   # carrega Pokémon, tipos e treinadores da API
        ├── components/            # PokemonCard, PokemonList, PokemonDetails, PokemonForm, ...
        └── pages/                 # Pokédex, Treinadores, Comparar, Equipe IA
```

## ✅ Pré-requisitos

- **Java 17 ou mais novo** (`java -version`)
- **Node.js 20.19 ou mais novo** (`node -v`)
- Uma conta gratuita no **[MongoDB Atlas](https://www.mongodb.com/cloud/atlas)**

## 🔐 1. Configurar o MongoDB Atlas

1. Crie um **cluster gratuito** (plano Free).
2. Crie um **usuário do banco** (Database Access / Database Users) com nome e senha.
   Prefira uma senha só com letras e números: caracteres como `@`, `:` e `/` quebram a URL de conexão.
3. Libere seu IP em **Network Access** (IP Access List): use "Add current IP address".
   Se for rodar em outros computadores, pode liberar `0.0.0.0/0` (qualquer IP) só durante o desenvolvimento.
4. Em **Connect → Drivers**, copie a *connection string*. Ela tem este formato:
   ```text
   mongodb+srv://<usuario>:<senha>@<seu-cluster>.mongodb.net/?retryWrites=true&w=majority
   ```
5. Na pasta `backend/`, copie o arquivo `.env.example` para `.env` e preencha:
   ```properties
   MONGODB_URI=mongodb+srv://usuario:senha@seu-cluster.mongodb.net/?retryWrites=true&w=majority
   MONGODB_DATABASE=pokedex
   ```

> 🔒 O arquivo `.env` está no `.gitignore`: **as credenciais não vão para o GitHub**.
> O Spring Boot lê esse arquivo pela linha `spring.config.import` do `application.properties`.
> Também dá para usar variáveis de ambiente do sistema com os mesmos nomes.

Não é preciso criar o banco nem as coleções: na primeira execução o backend cria tudo e
**popula o MongoDB a partir do `Script_Pokedex.sql`** (veja [Carga inicial](#-carga-inicial-script_pokedexsql--mongodb)).

## ▶️ 2. Rodar o backend (Spring Boot)

```bash
cd backend

# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Na primeira vez o Maven Wrapper baixa o Maven e as dependências (demora alguns minutos).
Quando aparecer no log `MongoDB populado a partir de ...: 151 Pokémon, 18 tipos e 12 treinadores`,
a API está pronta em **http://localhost:8080/api/pokemons**.

## ▶️ 3. Rodar o frontend (React + Vite)

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173**. O Vite repassa tudo que começa com `/api` para o backend em
`http://localhost:8080` (configurado no `vite.config.ts`). Se o backend estiver desligado,
a Pokédex mostra o aviso "Sem conexão com a API" com um botão para tentar de novo.

## 🌐 API REST

| Método   | Endpoint                       | Descrição |
| -------- | ------------------------------ | --------- |
| `GET`    | `/api/pokemons`                | Lista todos os Pokémon (ordenados pelo número) |
| `GET`    | `/api/pokemons?name=char`      | ⭐ Busca por parte do nome |
| `GET`    | `/api/pokemons?type=Fire`      | ⭐ Consulta por tipo (pode combinar com `name`) |
| `GET`    | `/api/pokemons/{id}`           | Busca um Pokémon pelo ID |
| `POST`   | `/api/pokemons`                | Cadastra um Pokémon (o ID é gerado se não for enviado) |
| `PUT`    | `/api/pokemons/{id}`           | Atualiza um Pokémon |
| `DELETE` | `/api/pokemons/{id}`           | Remove um Pokémon (e tira ele dos times dos treinadores) |
| `GET`    | `/api/types`                   | Lista os tipos |
| `GET`    | `/api/trainers`                | ⭐ Lista os treinadores salvos no MongoDB |
| `GET`    | `/api/trainers/{id}`           | ⭐ Busca um treinador |
| `GET`    | `/api/trainers/{id}/pokemons`  | ⭐ Pokémon do treinador (relação treinador → Pokémon) |
| `POST`   | `/api/equipe`                  | Recomendação de equipe com IA (opcional) |

⭐ = desafios opcionais da atividade.

**Corpo do `POST` e do `PUT`:**

```json
{
  "name": "Pikachu Rei",
  "types": ["Electric"],
  "stats": { "hp": 120, "attack": 80, "defense": 60, "specialAttack": 110, "specialDefense": 70, "speed": 130 },
  "imageUrl": "https://exemplo.com/imagem.png"
}
```

- `name` é obrigatório; `types` aceita até 2 tipos existentes; cada atributo vai de 1 a 255.
- `imageUrl` é opcional: sem ela, os 151 originais usam a arte oficial e os novos mostram uma Pokébola.

**Respostas de erro** vêm em JSON, com o status HTTP certo (`400`, `404`, `409`):

```json
{ "status": 400, "message": "Informe o nome", "fields": { "name": "Informe o nome", "stats.hp": "Máximo 255" } }
```

### Testar os endpoints

O arquivo [`backend/requests.http`](backend/requests.http) tem uma chamada pronta para cada
endpoint. No VS Code, instale a extensão **REST Client** e clique em "Send Request" acima de cada uma.
No Postman, Insomnia ou Thunder Client, use os mesmos métodos, URLs e corpos.

## 🗄️ Modelagem no MongoDB

O script SQL tem 5 tabelas. No MongoDB elas viraram 3 coleções:

| SQL (relacional)                              | MongoDB (documentos) |
| --------------------------------------------- | -------------------- |
| `Pokemon` + `Rel_Pokemon_Type` + `Types`      | coleção **`pokemons`**: os tipos ficam **dentro** do documento, como lista de nomes, e os atributos num subdocumento `stats` |
| `Types`                                       | coleção **`types`** (usada no filtro e no formulário) |
| `Trainers` + `Rel_Trainer_Pokemon`            | coleção **`trainers`**: a relação vira uma lista de **referências** (`pokemonIds`) |

**Documento de `pokemons`:**

```json
{
  "_id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": ["Electric"],
  "imageUrl": "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png"
}
```

**Documento de `trainers`:**

```json
{ "_id": 6, "name": "Koga", "badges": 5, "pokemonIds": [48, 48, 48, 49] }
```

Por que assim? A Pokédex sempre mostra o Pokémon junto com seus tipos e atributos, então
**embutir** essas informações evita "joins": uma leitura traz tudo. Já os treinadores apontam
para Pokémon que existem por conta própria (e podem ser editados ou excluídos), então usam
**referências** pelo ID.

## 📄 Carga inicial (`Script_Pokedex.sql` → MongoDB)

Não é preciso MySQL. Ao iniciar, o backend:

1. Lê o `Script_Pokedex.sql` como texto (o `pom.xml` copia o arquivo da raiz para dentro do `.jar`).
2. Interpreta os comandos `INSERT INTO ... VALUES ...` (classe `seed/SqlScriptParser`).
3. Monta os documentos juntando as tabelas de relacionamento (classe `seed/SeedData`).
4. Salva nas coleções `pokemons`, `types` e `trainers` (classe `seed/DataSeeder`).

Isso só acontece se a coleção `pokemons` estiver vazia, para não apagar o que foi cadastrado
ou editado. Para voltar aos dados originais, rode uma vez com `POKEDEX_SEED_RESET=true` no `.env`
(depois volte para `false`).

## ⚛️ O que mudou no frontend

- O `pokedex-data.json` foi removido: Pokémon, tipos e treinadores vêm da API
  (`src/lib/api.ts` e `src/context/DataProvider.tsx`).
- Pesquisa, filtro por tipo, detalhes, atributos, favoritos, comparação, ordenação,
  tema claro/escuro e treinadores continuam funcionando como na Atividade 03.
- **Cadastrar:** botão **＋ Novo Pokémon** na tela principal.
- **Editar e excluir:** botões **✏️ Editar** e **🗑️ Excluir** na janela de detalhes. A exclusão pede confirmação.
- Mensagens de sucesso e erro aparecem no canto da tela, e os erros de validação da API aparecem embaixo de cada campo.

## 🤖 Equipe IA (opcional)

A página **Equipe IA** pede ao Google Gemini a melhor equipe contra um adversário. A chamada
agora é feita pelo backend (`TeamService`), então a chave fica só no servidor:

```properties
# backend/.env
GEMINI_API_KEY=sua-chave
GEMINI_MODEL=gemini-3.5-flash-lite
```

Crie a chave no [Google AI Studio](https://aistudio.google.com/apikey). Se o modelo estiver
sobrecarregado, o backend tenta outros modelos automaticamente. Sem chave, o restante da
Pokédex funciona normalmente.

## 🧪 Testes

```bash
# Backend: leitura do Script_Pokedex.sql
cd backend && mvnw.cmd test        # Linux/macOS: ./mvnw test

# Frontend: pesquisa, filtros e cadastro/edição/exclusão (com a API simulada)
cd frontend && npm test
```

## 🖼️ Fontes externas

- Imagens: [PokeAPI/sprites](https://github.com/PokeAPI/sprites) (arte oficial)
- Altura, peso, habilidades e descrição: [PokéAPI](https://pokeapi.co)
