# Trading FIX – Simulador de Ordens com Protocolo FIX

Este projeto é um **simulador simplificado de fluxo de ordens** em um ambiente financeiro, usando **Java + Spring Boot + PostgreSQL + Flyway** e modelando o envio de ordens via um **gateway FIX** (simulado, sem conexão real com corretora/B3).

A ideia é **estudar na prática**:

- Como o **protocolo FIX** se encaixa dentro de uma aplicação de trading.
- Como estruturar um backend com **APIs REST**, **camadas bem definidas**, **eventos internos** e **migrações de banco**.
- Como preparar uma base para discutir **escalabilidade, desempenho e arquitetura** em entrevistas técnicas (especialmente para bancos).

---

## 1. O que é o protocolo FIX e que problemas ele resolve?

**FIX (Financial Information eXchange)** é um protocolo de comunicação voltado para o mercado financeiro, usado globalmente para troca de mensagens como:

- Envio de **ordens de compra e venda** (NewOrderSingle, Cancel, Replace etc.).
- **Execution Reports** (confirmações, rejeições, fills, cancels).
- **Market Data** (cotações, livros de ofertas, etc. – via FIX ou FIX/FAST).

Ele resolve principalmente:

- **Padronização** da comunicação entre bolsas, corretoras, bancos, fintechs e provedores de liquidez.
- **Baixa latência** nas mensagens (essencial para trading).
- **Confiabilidade e rastreabilidade** das ordens (cada mensagem tem identificadores, timestamps, etc.).
- **Interoperabilidade**: em vez de cada player inventar seu próprio protocolo proprietário, todos falam FIX.

Na prática, se você trabalha em um banco/corretora, é muito provável que o **núcleo de integrações com a bolsa** seja baseado em FIX (ou algo muito próximo disso).

---

## 2. Aplicabilidade do FIX no mundo real

Alguns cenários típicos de uso do FIX:

- **Envio de ordens** de ações, opções, futuros, renda fixa, derivativos, etc.
- **Integração entre OMS/EMS** (Order Management System / Execution Management System) e brokers.
- **HFT e algoritmos de trading**, onde latência e throughput são críticos.
- **Market making** e **liquidez eletrônica**, onde robôs atualizam ofertas o tempo todo.
- **Integração entre bancos, asset managers e corretoras globais**.

Neste projeto, o FIX é **simulado**, mas o fluxo é o mesmo conceito:

1. A aplicação recebe uma ordem via REST.
2. Persiste a ordem.
3. Publica um evento interno simulando o envio para a “bolsa” via FIX.
4. Simula um **Execution Report** de retorno (ordem executada ou rejeitada).

Isso te dá uma visão de **como você encaixaria um real FIX Engine** na arquitetura.

---

## 3. Tecnologias e ferramentas utilizadas

- **Linguagem / Plataforma**
  - Java 17
- **Framework Web & Backend**
  - Spring Boot 4.x
  - Spring Web MVC
  - Spring Data JPA
- **Banco de Dados**
  - PostgreSQL 16 (rodando em Docker)
- **Migrações de Banco**
  - Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`)
- **Conexão e Pooling**
  - HikariCP (via Spring Boot)
- **Ferramentas de acesso ao banco**
  - DataGrip (JetBrains) para visualizar o PostgreSQL
- **Build & Dependências**
  - Maven
- **Outros**
  - Lombok (para reduzir boilerplate)
  - Docker (container do PostgreSQL)
  - Logs com SLF4J / Logback

---

## 4. Arquitetura do projeto + diagrama

A arquitetura é organizada em camadas, seguindo um modelo simples, mas compatível com ideias de arquitetura em camadas/hexagonal:

- **API / Entrypoint**
  - `OrderController` expõe as rotas REST para criação e consulta de ordens.
- **Serviço / Regras de Negócio**
  - `OrderService` orquestra criação da ordem, persistência e publicação do evento.
- **Persistência**
  - `OrderRepository` (Spring Data JPA) para acesso ao banco.
  - `OrderEntity` mapeada com JPA para a tabela `orders`.
- **Eventos internos**
  - `OrderRequestedEvent`
  - `ExecutionReportEvent`
  - `OrderProcessor` como listener dos eventos.
- **Integração FIX (simulada)**
  - `FixGateway` (interface)
  - `FixGatewayImpl` (simulação de envio FIX + retorno do Execution Report).

### Diagrama de Arquitetura

![Arquitetura da aplicação](docs/architecture.png)

### 🔄 Visão Lógica do Fluxo

![Fluxo da aplicação](docs/fluxo.png)

---

## 🧩 5. Principais Classes e Interfaces Relacionadas ao FIX

Aqui estão os pontos-chave onde o conceito de FIX aparece no código:

---

### `FixGateway` (interface)

Responsável por definir o contrato de envio de ordens para o provedor FIX (ou Bolsa).

📌 Benefícios:

* Desacopla a aplicação da tecnologia de integração real (ex.: QuickFIX/J no futuro)
* Facilita testes e simulações

```java
public interface FixGateway {
    boolean enviarOrdem(OrderEntity order);
}
```

---

### `FixGatewayImpl` (implementação simulada)

* Implementa a interface `FixGateway`
* Monta uma **mensagem FIX simulada**
* Usa `String.format` para criar a mensagem no padrão FIX:

```
8=FIX.4.2|35=D|55=PETR4|54=1|38=100|44=27.50|11=1|10=000|
```

📌 Significados dos campos:

| Campo        | Tag FIX | Descrição                     |
| ------------ | ------- | ----------------------------- |
| Símbolo      | `55`    | Código do ativo               |
| Side         | `54`    | 1 = Buy / 2 = Sell            |
| Quantidade   | `38`    | Quantidade de contratos/ações |
| Preço limite | `44`    | Preço definido para execução  |
| ClOrdID      | `11`    | ID da ordem no sistema        |

🧠 Retorno assíncrono:

* Utiliza `CompletableFuture.runAsync(...)` para simular um `ExecutionReportEvent`

---

### `OrderProcessor` (listener de eventos)

* Ouve eventos do tipo `OrderRequestedEvent`
* Envia a ordem para o FIX através de `FixGateway`
* Simula o comportamento de um **OMS interno**

---

### `ExecutionReportEvent`

* Simula a resposta da Bolsa
* Informa:

  * `orderId`
  * `executed` (booleano)
  * `reason` (string)

---

## 🚀 6. Fluxo da Aplicação

Fluxo completo do ciclo da requisição:

1️⃣ Cliente envia requisição:

```http
POST /api/orders
Content-Type: application/json
```

```json
{
  "clientId": "cliente123",
  "symbol": "PETR4",
  "side": "BUY",
  "quantity": 100,
  "priceLimit": 27.5
}
```

2️⃣ `OrderController` delega para `OrderService`

3️⃣ `OrderService`

* Converte JSON para `OrderEntity`
* Persiste no banco via `OrderRepository`
* Emite `OrderRequestedEvent`

4️⃣ `OrderProcessor` recebe o evento

5️⃣ `FixGatewayImpl`

* Monta mensagem FIX
* Loga envio da ordem
* Simula delay (`Thread.sleep(2000)`)
* Publica `ExecutionReportEvent`

6️⃣ Eventualmente, outro serviço pode:

* Atualizar status da ordem → `EXECUTED` / `REJECTED`

---

## ⚡ 7. Resultados de Desempenho

Este projeto tem foco **didático**, mas já inclui conceitos de alta performance:

* 🔹 HikariCP — Pool de conexões eficiente
* 🔹 Processamento **assíncrono** de mensagens
* 🔹 API responde rapidamente e fluxo de FIX segue independente

Melhorias possíveis em ambiente real:

* FIX Engine dedicado
* Fila de mensagens para desacoplar serviços
* Escalabilidade horizontal via containers e Kubernetes

📌 O principal ganho aqui:

> “Persistência rápida e processamento externo não bloqueante”

---

## 📈 8. Escalabilidade — Cenários e Abordagens

### 8.1 — Escalabilidade horizontal da API

* Docker + múltiplas instâncias
* API Gateway (Kong, NGINX, Spring Cloud Gateway)
* Load Balancer

### 8.2 — Microsserviços

| Serviço             | Responsabilidade                    |
| ------------------- | ----------------------------------- |
| Order API           | CRUD + autenticação                 |
| Execution Service   | Envio FIX + Execution Reports       |
| Market Data Service | Consumo de preços, livro de ofertas |

### 8.3 — Fila/Mensageria

* Kafka / RabbitMQ / AWS SQS / Azure Service Bus

📌 Tópicos

* `orders.requested`
* `orders.execution-reports`

### 8.4 — Observabilidade e Resiliência

* Tracing: OpenTelemetry / Zipkin / Jaeger
* Metrics: Prometheus + Grafana
* Resilience4j (retries + circuit breaker)

---

## ⬇️ 9. Baixar o Projeto Localmente

```bash
git clone https://github.com/<seu-usuario>/<seu-repo>.git
cd <seu-repo>
```

Substitua `<seu-usuario>` e `<seu-repo>` pelos dados reais do seu GitHub.

---

## 🧱 10. Dependências e Requisitos Mínimos

| Tecnologia        | Versão                       |
| ----------------- | ---------------------------- |
| **Java**          | 17+                          |
| **Maven**         | 3.8+                         |
| **Docker**        | Para subir o PostgreSQL      |
| **PostgreSQL**    | 16                           |
| IDE (recomendado) | IntelliJ                     |
| Opcional          | DataGrip / DBeaver / pgAdmin |

Dependências no Maven:

* Spring Boot (`Web`, `JPA`, `Flyway`)
* PostgreSQL Driver
* Lombok

---

## ▶️ 11. Executando o Projeto Localmente

### 11.1 — Subir PostgreSQL com Docker

```bash
docker run --name testfix \
 -e POSTGRES_USER=postgres \
 -e POSTGRES_PASSWORD=postgres \
 -e POSTGRES_DB=testfixdb \
 -p 15432:5432 \
 -d postgres:16
```

### 11.2 — Verificar se o banco está ok

```bash
docker exec -it testfix psql -U postgres -d testfixdb
```

### 11.3 — Build do projeto

```bash
mvn clean install -DskipTests
```

### 11.4 — Rodar aplicação

```bash
mvn spring-boot:run
```

Servidor disponível em:

👉 [http://localhost:8080](http://localhost:8080)

### 11.5 — Testar criação de ordem

```http
POST http://localhost:8080/api/orders
Content-Type: application/json
```

```json
{
  "clientId": "cliente123",
  "symbol": "PETR4",
  "side": "BUY",
  "quantity": 100,
  "priceLimit": 27.5
}
```

### Resultado esperado

Logs exibirão:

* `insert into orders ...`
* `OrderProcessor recebeu OrderRequestedEvent ...`
* `Enviando mensagem FIX ...`
* `ExecutionReportEvent ...`

Você pode verificar no banco:

```sql
SELECT * FROM orders;
```

---

📌 Se você usar este projeto em entrevista técnica, ele serve como gancho para explicar:

* FIX
* Integração com Bolsa
* Arquitetura em Camadas + Eventos
* Banco versionado com Flyway
* Escalabilidade e Microservices
* Boas práticas de mercado financeiro

---

🚀 Pronto! Agora você ja conhece um excelente protocolo usado no cenário financeiro e fintechs aqui no Brasil, mas também no mundo! 💪




