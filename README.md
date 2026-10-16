# 🛒 Ecossistema TechCommerce

---

<details>
  <summary><b>🇧🇷 Clique aqui para ler os detalhes do projeto</b></summary>

  ### 📌 Resumo
  O **TechCommerce Ecosystem** é uma plataforma de microserviços distribuídos pronta para produção. Ela foi projetada para demonstrar práticas modernas de engenharia de software, padrões arquiteturais escaláveis e infraestrutura Cloud-Native.

  O sistema gerencia todo o ciclo de vida de um e-commerce de ponta a ponta: autenticação de usuários, gerenciamento de catálogo, rastreamento de estoque em tempo real, carrinhos de compras de alta performance, orquestração de pedidos via mensagens baseadas em eventos e processamento resiliente de webhooks de pagamento.

  ### 🏗️ Arquitetura e Princípios Fundamentais
  A plataforma adere estritamente aos conceitos de **Clean Architecture (Arquitetura Limpa)** e **Domain-Driven Design (DDD)**, desacoplando a lógica de negócios das dependências de frameworks, bancos de dados e mensageria.

  ```mermaid
  graph TD
      %% Definição dos Nós
      Client[API Gateway / Cliente]
      
      subgraph Microservices[Ecossistema de Microserviços]
          Auth[Serviço de Autenticação<br>Spring Security + JWT]
          Order[Serviço de Pedidos<br>Domínio Core + Webhook]
          Notify[Serviço de Notificações<br>Consumidor de Eventos]
      end

      Postgres[(PostgreSQL<br>Usuários e Autenticação)]
      Redis[(Cache Redis<br>Carrinho e Catálogo)]
      Rabbit[RabbitMQ<br>Broker de Eventos]
      LocalStack[AWS LocalStack<br>Buckets S3 e Integração SQS]

      %% Fluxos e Conexões
      Client -->|HTTP / REST| Auth
      Client -->|HTTP / REST| Order

      Auth --> Postgres
      Order --> Redis
      
      Order -->|AMQP / RabbitMQ| Rabbit
      Rabbit --> Notify

      Redis --> LocalStack
      Rabbit --> LocalStack

      %% Estilização Visual
      style Client fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Microservices fill:#1a202c,stroke:#4a5568,stroke-width:2px,color:#fff
      style Postgres fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Redis fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Rabbit fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style LocalStack fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
  ```

</details>



<details>
  <summary><b>🇺🇸 Click here to read the project details</b></summary>

  ### 📌 Summary
  The **TechCommerce Ecosystem** is a production-ready, distributed microservices platform. It was designed to showcase modern software engineering practices, scalable architectural patterns, and Cloud-Native infrastructure.

  The system manages the entire end-to-end e-commerce lifecycle: user authentication, catalog management, real-time inventory tracking, high-performance shopping carts, order orchestration via event-driven messaging, and resilient payment webhook processing.

  ### 🏗️ Architecture & Core Principles
  The platform strictly adheres to **Clean Architecture** and **Domain-Driven Design (DDD)** concepts, decoupling business logic from framework dependencies, databases, and message brokers.

  ```mermaid
  graph TD
      %% Nodes Definition
      Client[API Gateway / Client]
      
      subgraph Microservices[Microservices Ecosystem]
          Auth[Auth Service<br>Spring Security + JWT]
          Order[Order Service<br>Core Domain + Webhook]
          Notify[Notification Service<br>Event Consumer]
      end

      Postgres[(PostgreSQL<br>Users & Auth)]
      Redis[(Redis Cache<br>Carts / Catalog)]
      Rabbit[RabbitMQ<br>Event Broker]
      LocalStack[AWS LocalStack<br>S3 Buckets & SQS Integration]

      %% Flows & Connections
      Client -->|HTTP / REST| Auth
      Client -->|HTTP / REST| Order

      Auth --> Postgres
      Order --> Redis
      
      Order -->|AMQP / RabbitMQ| Rabbit
      Rabbit --> Notify

      Redis --> LocalStack
      Rabbit --> LocalStack

      %% Styling
      style Client fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Microservices fill:#1a202c,stroke:#4a5568,stroke-width:2px,color:#fff
      style Postgres fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Redis fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style Rabbit fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
      style LocalStack fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff
  ```

</details>




<details>
  <summary>Diagrama de Entidade-Relacionamento (DER)</summary>

O esquema relacional é gerenciado usando PostgreSQL com scripts de migração automatizados via Flyway.

  ```mermaid
erDiagram
    USERS ||--o{ ORDERS : "faz"
    PRODUCTS ||--o{ INVENTORIES : "tem estoque rastreado em"
    ORDERS ||--|{ ORDER_ITEMS : "contém"
    PRODUCTS ||--o{ ORDER_ITEMS : "é pedido via"

    USERS {
        uuid id PK
        string name
        string email
        string cpf
        string password_hash
        timestamp created_at
    }

    PRODUCTS {
        uuid id PK
        string name
        string description
        decimal price
        string sku
        boolean active
        timestamp created_at
    }

    INVENTORIES {
        uuid id PK
        uuid product_id FK
        integer quantity
        timestamp updated_at
    }

    ORDERS {
        uuid id PK
        uuid user_id FK
        string status "PENDING, PAID, CANCELLED, SHIPPED"
        decimal total_amount
        timestamp created_at
    }

    ORDER_ITEMS {
        uuid id PK
        uuid order_id FK
        uuid product_id FK
        integer quantity
        decimal unit_price
    }
  ```

</details>
