# 🥟 Baozi Store — API REST

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![H2 Database](https://img.shields.io/badge/H2%20Database-In--Memory-005571?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

API REST desenvolvida em **Java com Spring Boot** para informatizar o controle básico de **clientes**, **produtos** e **pedidos simples** da **Baozi Store** (loja artesanal de pão chinês), como atividade prática da disciplina de **Desenvolvimento Web Back-End** (UNINTER – Engenharia de Software).

---

## ✨ Funcionalidades

- **Clientes (`/clientes`)**: cadastro, listagem geral, consulta por ID, atualização e remoção (com proteção contra exclusão de clientes vinculados a pedidos).
- **Produtos (`/produtos`)**: cadastro, listagem geral, consulta por ID, atualização e remoção (com controle de preço, disponibilidade em estoque e integridade referencial).
- **Pedidos (`/pedidos`)**: registro de pedidos simples associando um cliente, um produto e uma quantidade, validando existência do cliente, existência do produto e disponibilidade em estoque (`estoque = true`).
- **Validação e tratamento global de erros**: respostas JSON padronizadas para `400 Bad Request`, `404 Not Found` e `409 Conflict`.
- **Console H2 integrado**: visualização direta das tabelas e registros em memória durante a execução local.

---

## 🛠️ Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring Web MVC**
- **Spring Data JPA / Hibernate**
- **Spring Validation (Bean Validation)**
- **H2 Database** (banco relacional em memória com Console Web)
- **Lombok**
- **Spring Boot DevTools**
- **JUnit 5 & MockMvc** (testes de integração)

---

## 🧱 Arquitetura do Projeto

```text
src/
├── main/
│   ├── java/com/uninter/trabalhdevbackend/
│   │   ├── controller/        # Endpoints REST (ClienteController, ProdutoController, PedidoController)
│   │   ├── service/           # Regras de negócio e validações de integridade
│   │   ├── repository/        # Interfaces Spring Data JPA
│   │   ├── model/             # Entidades JPA (Cliente, Produto, Pedido)
│   │   ├── exception/         # GlobalExceptionHandler e exceções customizadas
│   │   └── TrabalhDevBAckEndApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/uninter/trabalhdevbackend/
        ├── BaoziStoreApiIntegrationTest.java
        └── TrabalhDevBAckEndApplicationTests.java
```

---

## 📐 Diagrama de Caso de Uso (UML)

![Diagrama de Caso de Uso UML — Baozi Store](docs/diagrama-caso-de-uso.png)

---

## 🗄️ Modelo de Dados

### `Cliente` (`clientes`)
| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `Long` | Identificador único (auto-incremento) |
| `nome` | `String` | Nome do cliente (`@NotBlank`) |
| `clienteDesde` | `LocalDate` | Data de cadastro (preenchida com a data atual se omitida) |

### `Produto` (`produtos`)
| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `Long` | Identificador único (auto-incremento) |
| `nome` | `String` | Nome do produto (`@NotBlank`) |
| `preco` | `BigDecimal` | Preço unitário maior que zero (`@NotNull`, `@DecimalMin`) |
| `estoque` | `Boolean` | Disponibilidade em estoque (`@NotNull`) |

### `Pedido` (`pedidos`)
| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `Long` | Identificador único (auto-incremento) |
| `clienteId` | `Long` | Referência ao cliente (`@NotNull`, FK para `clientes.id`) |
| `produtoId` | `Long` | Referência ao produto (`@NotNull`, FK para `produtos.id`) |
| `quantidade` | `Integer` | Quantidade solicitada (`@NotNull`, `@Min(1)`) |

---

## 🔌 Endpoints da API

URL base local: `http://localhost:8080`

| Recurso | Método | Endpoint | Descrição | Status |
| :--- | :---: | :--- | :--- | :---: |
| **Clientes** | `POST` | `/clientes` | Cadastra um cliente | `201` |
| | `GET` | `/clientes` | Lista todos os clientes | `200` |
| | `GET` | `/clientes/{id}` | Busca cliente por ID | `200` / `404` |
| | `PUT` | `/clientes/{id}` | Atualiza cliente por ID | `200` / `404` |
| | `DELETE` | `/clientes/{id}` | Remove cliente por ID | `204` / `404` / `409` |
| **Produtos** | `POST` | `/produtos` | Cadastra um produto | `201` |
| | `GET` | `/produtos` | Lista todos os produtos | `200` |
| | `GET` | `/produtos/{id}` | Busca produto por ID | `200` / `404` |
| | `PUT` | `/produtos/{id}` | Atualiza produto por ID | `200` / `404` |
| | `DELETE` | `/produtos/{id}` | Remove produto por ID | `204` / `404` / `409` |
| **Pedidos** | `POST` | `/pedidos` | Registra um pedido | `201` / `400` / `404` |
| | `GET` | `/pedidos` | Lista todos os pedidos | `200` |
| | `GET` | `/pedidos/{id}` | Busca pedido por ID | `200` / `404` |
| | `PUT` | `/pedidos/{id}` | Atualiza pedido por ID | `200` / `400` / `404` |
| | `DELETE` | `/pedidos/{id}` | Remove pedido por ID | `204` / `404` |

### Exemplos de Requisição (JSON)

**Criar Cliente (`POST /clientes`)**
```json
{
  "nome": "KauanAlexandre5194904",
  "clienteDesde": "2026-03-01"
}
```

**Criar Produto (`POST /produtos`)**
```json
{
  "nome": "Baozi Tradicional de Carne Suína",
  "preco": 12.50,
  "estoque": true
}
```

**Criar Pedido (`POST /pedidos`)**
```json
{
  "clienteId": 1,
  "produtoId": 1,
  "quantidade": 4
}
```

---

## 🚀 Como Executar Localmente

### Pré-requisitos
- **Java 21+** instalado

### Rodando a aplicação
```bash
# Clonar o repositório
git clone https://github.com/KaAlexandre/BaoziStore.git
cd BaoziStore

# Iniciar a aplicação (Linux / macOS)
./mvnw spring-boot:run

# Ou no Windows
mvnw.cmd spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

### Acessando o Console H2
Com a aplicação rodando, acesse:
- **URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:baozistore`
- **User Name:** `sa`
- **Password:** *(em branco)*

---

## 🧪 Executando os Testes Automatizados

```bash
./mvnw test
```

Os testes de integração em `BaoziStoreApiIntegrationTest` cobrem o fluxo completo de CRUD das três entidades, validações de entrada, controle de estoque e integridade referencial.

---

## 👨‍💻 Autor

**Kauan Alexandre**  
Engenharia de Software — UNINTER (RU: `5194904`)  
GitHub: [@KaAlexandre](https://github.com/KaAlexandre)
