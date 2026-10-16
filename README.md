# 🛒 Ecossistema TechCommerce

---

<details open>
<summary><b>🇧🇷 Clique aqui para ler os detalhes do projeto</b></summary>

### 📌 Resumo

O **TechCommerce Ecosystem** é uma plataforma de microserviços distribuídos pronta para produção. Ela foi projetada para demonstrar práticas modernas de engenharia de software, padrões arquiteturais escaláveis e infraestrutura Cloud-Native — **sem qualquer custo de hospedagem ou execução em nuvem**.

O sistema gerencia todo o ciclo de vida de um e-commerce de ponta a ponta: autenticação de usuários, gerenciamento de catálogo, rastreamento de estoque em tempo real, carrinhos de compras de alta performance, orquestração de pedidos via mensagens baseadas em eventos e processamento resiliente de webhooks de pagamento.

---

### 🏗️ Arquitetura e Princípios Fundamentais

A plataforma adere estritamente aos conceitos de **Clean Architecture** (Arquitetura Limpa) e **Domain-Driven Design (DDD)**, desacoplando a lógica de negócios das dependências de frameworks, bancos de dados e mensageria.

```text
                               ┌────────────────────────────────┐
                               │     API Gateway / Cliente      │
                               └───────────────┬────────────────┘
                                               │ HTTP / REST
                                               ▼
┌──────────────────────────────────────────────────────────────────────────────────────────────┐
│                                  Ecossistema de Microserviços                                │
│                                                                                              │
│   ┌─────────────────────────┐     ┌─────────────────────────┐     ┌──────────────────────┐   │
│   │     Serviço de Autent.  │     │   Serviço de Pedidos    │     │Serviço de Notificações│  │
│   │ (Spring Security + JWT) │     │ (Domínio Core + Webhook)│     │ (Consumidor de Event)│   │
│   └────────────┬────────────┘     └────────────┬────────────┘     └──────────▲───────────┘   │
│                │                               │                             │               │
└────────────────┼───────────────────────────────┼─────────────────────────────┼───────────────┘
                 │                               │                             │
                 ▼                               ▼                             │ (AMQP / RabbitMQ)
        ┌─────────────────┐             ┌─────────────────┐           ┌────────┴────────┐
        │   PostgreSQL    │             │   Cache Redis   │           │    RabbitMQ     │
        │(Usuários e Auth)│             │(Carrinho/Catál.)│           │(Broker de Event)│
        └─────────────────┘             └─────────────────┘           └─────────────────┘
                                                 │                             │
                                                 ▼                             ▼
                                        ┌───────────────────────────────────────────────┐
                                        │                 AWS LocalStack                │
                                        │       (Buckets S3 e Integração SQS)           │
                                        └───────────────────────────────────────────────┘
```

</details>





<details>
  <summary>Clique aqui para expandir o Diagrama de Entidade-Relacionamento (DER)</summary>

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
