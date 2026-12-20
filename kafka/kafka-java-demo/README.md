

# Kafka Java Demo — Spring Boot

## 1. Overview

This project demonstrates the integration of **Kafka with Java and Spring Boot** through a simple e-commerce order management example.

The application allows you to:

- Expose a REST API to create an order.
- Publish the order to a Kafka topic.
- Automatically consume the message using Spring Kafka.
- Visualize messages and consumer groups using Kafka UI.

## 2. Technologies

- Java 21
- Spring Boot 3.4.3
- Spring Kafka
- Apache Kafka
- Maven
- Docker Compose
- Kafka UI

## 3. Architecture

```text
HTTP Client
    |
    | POST /api/commandes
    v
Spring Boot REST API
    |
    v
CommandeProducer
    |
    | KafkaTemplate
    v
Kafka Broker
    |
    v
Topic: commandes
(3 partitions)
    |
    v
CommandeConsumer
    |
    | @KafkaListener
    v
Order Processing
```

Kafka UI is used to visualize topics, messages, and consumer groups.

## 4. Project Structure

```text
kafka-java-demo/
│
├── pom.xml
│
└── src/
    └── main/
        ├── java/com/example/kafka/
        │   ├── KafkaJavaDemoApplication.java
        │   ├── config/
        │   │   └── KafkaConfig.java
        │   ├── model/
        │   │   └── Commande.java
        │   ├── producer/
        │   │   └── CommandeProducer.java
        │   ├── consumer/
        │   │   └── CommandeConsumer.java
        │   └── controller/
        │       └── CommandeController.java
        │
        └── resources/
            └── application.yml
```

## 5. Kafka Configuration

In `src/main/resources/application.yml`:

```yaml
server:
  port: 8081

spring:
  application:
    name: kafka-java-demo

  kafka:
    bootstrap-servers: localhost:9092

    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      acks: all

    consumer:
      group-id: groupe-commandes
      auto-offset-reset: earliest
      enable-auto-commit: false

      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer

      properties:
        spring.json.trusted.packages: com.example.kafka.model
        spring.json.value.default.type: com.example.kafka.model.Commande

    listener:
      ack-mode: record
```

The Spring Boot application runs directly on the host machine. Therefore, it connects to Kafka using `localhost:9092`.

## 6. How It Works

### Producer

The `CommandeProducer` uses `KafkaTemplate` to send an order to the `commandes` topic.

```java
kafkaTemplate.send(
    "commandes",
    commande.id(),
    commande
);
```

The order is serialized into JSON using the Spring Kafka configuration.

### Consumer

The `CommandeConsumer` uses the `@KafkaListener` annotation:

```java
@KafkaListener(
    topics = "commandes",
    groupId = "groupe-commandes"
)
public void recevoirCommande(Commande commande) {
    System.out.println("New order received");
    System.out.println("ID: " + commande.id());
    System.out.println("Customer: " + commande.client());
    System.out.println("Amount: " + commande.montant());
    System.out.println("Status: " + commande.statut());
}
```

Spring Kafka automatically handles message polling and JSON deserialization into the Java `Commande` object.

### REST API

The API allows you to create an order and publish it to Kafka.

```http
POST http://localhost:8081/api/commandes
Content-Type: application/json
```

Request body:

```json
{
  "client": "Alice",
  "montant": 150
}
```

The HTTP response `202 Accepted` means that Kafka has acknowledged the message publication. It does not mean that the Consumer has completed its business processing.

## 7. Getting Started

### Start Kafka and Kafka UI

From the directory containing the `docker-compose.yml` file:

```bash
docker compose up -d
```

Check the running containers:

```bash
docker compose ps
```

### Build the Spring Boot project

From the `kafka-java-demo` directory:

```bash
mvn clean install
```

### Run the application

```bash
mvn spring-boot:run
```

The application listens on port `8081`.

## 8. Test the API

Send an order using curl:

```bash
curl -X POST http://localhost:8081/api/commandes \
-H "Content-Type: application/json" \
-d '{
  "client": "Alice",
  "montant": 150
}'
```

Expected response:

```json
{
  "id": "generated-id",
  "client": "Alice",
  "montant": 150.0,
  "statut": "NOUVELLE"
}
```

The Spring Boot console should display the details of the received order.

## 9. Visualize Messages with Kafka UI

Open:

http://localhost:8080

Check the following:

- Topic: `commandes`
- Number of partitions: `3`
- Published messages
- Consumer Group: `groupe-commandes`
- Consumer offsets

Kafka UI allows you to monitor the message flow from the REST API to the Consumer.

## 10. Important Notes

- The Producer publishes messages using `KafkaTemplate`.
- The Consumer receives messages using `@KafkaListener`.
- The `commandes` topic is configured with 3 partitions.
- The consumer group used is `groupe-commandes`.
- If Java and Python applications need to independently consume the same messages, they must use different consumer groups.

## 11. Possible Improvements

- Create and manage topics using `KafkaAdmin` and `NewTopic`.
- Retrieve Kafka metadata using `AdminClient`.
- Handle errors using `DefaultErrorHandler`.
- Implement a Dead Letter Topic.
- Configure multiple consumers.
- Monitor the application using Actuator and Micrometer.
- Develop a Kafka administration API.


