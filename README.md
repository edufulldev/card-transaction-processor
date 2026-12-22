# Card Transaction Processor

Sistema de processamento assíncrono de transações financeiras com cartões, desenvolvido utilizando Java 21, Kotlin, Spring Boot e Apache Kafka.

O projeto simula um ambiente financeiro baseado em microsserviços, aplicando conceitos de arquitetura distribuída, idempotência, mensageria, resiliência e controle de concorrência.

## Arquitetura

O sistema é composto por dois microsserviços independentes:

| Microsserviço | Tecnologia | Responsabilidade | Porta |
|---|---|---|---|
| Transaction Service | Java 21 | Recebimento, persistência e gerenciamento de transações | 8111 |
| Authorization Service | Kotlin | Autorização de cartões e controle de limite | 8112 |

O Transaction Service utiliza Arquitetura Hexagonal, separando domínio, aplicação e infraestrutura. Cada microsserviço possui seu próprio banco de dados.

## Stack tecnológica

- Java 21
- Kotlin
- Spring Boot
- Spring Data JPA / Hibernate
- Apache Kafka
- PostgreSQL
- Flyway
- Docker / Docker Compose
- Maven
- Spring Boot Actuator
- Git / GitHub

## Fluxo de processamento

1. O Transaction Service recebe uma transação via API REST.
2. A chave de idempotência é validada.
3. A transação é persistida com status PROCESSING.
4. Um evento é publicado no Kafka.
5. O Authorization Service consome o evento e valida o cartão, o limite disponível e as regras de pagamento.
6. O resultado da autorização é publicado no Kafka.
7. O Transaction Service atualiza o status para APPROVED ou DECLINED.

## Conceitos aplicados

- **Arquitetura Hexagonal:** separação das regras de negócio e infraestrutura.
- **Event-Driven Architecture:** comunicação assíncrona entre microsserviços.
- **Idempotência:** prevenção de processamento duplicado.
- **Optimistic Locking:** controle de concorrência utilizando @Version.
- **Retry e Exponential Backoff:** novas tentativas em caso de falhas recuperáveis.
- **Dead Letter Topic (DLT):** isolamento de mensagens com falhas de processamento.
- **Eventual Consistency:** atualização assíncrona do estado das transações.
- **Database per Service:** isolamento dos bancos de dados.
- **Health Check:** monitoramento da disponibilidade dos serviços.

## Tópicos Kafka

| Tópico | Finalidade |
|---|---|
| card.transaction.requested | Solicitação de autorização |
| card.transaction.result | Resultado da autorização |
| card.transaction.requested.DLT | Falhas no processamento da solicitação |
| card.transaction.result.DLT | Falhas no processamento do resultado |

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /api/transactions | Criar uma transação |
| GET | /api/transactions/{id} | Consultar uma transação |
| GET | /actuator/health | Verificar disponibilidade |
| GET | /actuator/metrics | Consultar métricas |

O endpoint de criação utiliza o header Idempotency-Key para identificar requisições duplicadas.

## Execução do projeto

Pré-requisitos: Java 21, Docker e Docker Compose.

1. Clonar o repositório.
2. Criar o arquivo .env a partir do .env.example e configurar as credenciais.
3. Executar docker compose up -d.
4. Criar os quatro tópicos Kafka com três partições e fator de replicação igual a um.
5. Compilar o projeto utilizando ./mvnw clean package -DskipTests.
6. Executar os arquivos JAR dos dois microsserviços.

As tabelas e os dados iniciais são gerenciados automaticamente pelo Flyway.

## Validação

O fluxo de integração foi validado manualmente, incluindo:

- Criação de transações via REST.
- Idempotência de requisições.
- Comunicação assíncrona entre Java e Kotlin.
- Autorização e atualização do limite do cartão.
- Encaminhamento de mensagens para DLT.
- Reprocessamento manual de mensagens.
- Atualização do status final da transação.

## Considerações

Este projeto possui finalidade educacional e demonstrativa, com foco em soluções distribuídas aplicadas ao mercado financeiro.

A implementação não contempla Transactional Outbox, garantia de processamento exactly-once, recuperação automática da DLT ou uma suíte de testes automatizados.

## Autor

**Eduardo César**

Engenheiro de Software Sênior | Java | Spring Boot | Microsserviços | Angular

- GitHub: https://github.com/edufulldev
- LinkedIn: https://www.linkedin.com/in/eduardocesarfulldev/
