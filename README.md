# spring-cloud-stream-kafka-multi-topics

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-ivan.franchin-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/ivan.franchin)

The goal of this project is to create two applications: one as a [`Spring Boot`](https://docs.spring.io/spring-boot/index.html) producer and the other as a `Spring Boot` consumer. We'll be using [`Spring for Apache Kafka`](https://docs.spring.io/spring-kafka/reference/index.html) and [`Spring Cloud Stream`](https://docs.spring.io/spring-cloud-stream/reference/).

Similar projects are: [`spring-kafka-de-serialization-types`](https://github.com/ivangfr/spring-kafka-de-serialization-types) and [`spring-cloud-stream-kafka-elasticsearch`](https://github.com/ivangfr/spring-cloud-stream-kafka-elasticsearch).

## Proof-of-Concepts & Articles

On [ivangfr.github.io](https://ivangfr.github.io), I have compiled my Proof-of-Concepts (PoCs) and articles. You can easily search for the technology you are interested in by using the filter. Who knows, perhaps I have already implemented a PoC or written an article about what you are looking for.

## Additional Readings

- \[**Medium**\] [**Implementing a Kafka Producer and Consumer using Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-a-kafka-producer-and-consumer-using-spring-cloud-stream-d4b9a6a9eab1)
- \[**Medium**\] [**Implementing Unit Tests for a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-unit-tests-for-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-f7a98a89fcf2)
- \[**Medium**\] [**Implementing End-to-End testing for a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-end-to-end-testing-for-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-fbf5e666899e)
- \[**Medium**\] [**Configuring Distributed Tracing with Zipkin in a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/configuring-distributed-tracing-with-zipkin-in-a-kafka-producer-and-consumer-that-uses-spring-cloud-9f1e55468b9e)
- \[**Medium**\] [**Using Cloudevents in a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/using-cloudevents-in-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-9c51670b5566)
- \[**Medium**\] [**Running in Minikube (Kubernetes) a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/running-in-minikube-kubernetes-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-d50b2dbfc5ea)

## Examples

- ### [spring-kafka](https://github.com/ivangfr/spring-cloud-stream-kafka-multi-topics/tree/master/spring-kafka#spring-cloud-stream-kafka-multi-topics)

  ```mermaid
  flowchart LR
      subgraph users ["Users"]
          HTTP["REST Clients"]
      end

      subgraph producer ["producer-kafka\n(Spring Boot)"]
          RestCtrl["NewsController / AlertController\n/api/news, /api/alerts"]
          KafkaTemplate["KafkaTemplate"]
      end

      subgraph kafka ["Kafka"]
          Broker["Kafka Broker\nkafka:9092 / localhost:29092"]
          NewsTopic["spring.kafka.news\nTopic"]
          AlertTopic["spring.kafka.alert\nTopic"]
      end

      subgraph consumer ["consumer-kafka\n(Spring Boot)"]
          NewsListener["@KafkaListener\nnewsConsumerGroup"]
          AlertListener["@KafkaListener\nalertConsumerGroup"]
      end

      HTTP -->|"POST /api/news\nPOST /api/alerts"| RestCtrl
      RestCtrl -->|"sends news"| KafkaTemplate
      RestCtrl -->|"sends alert"| KafkaTemplate
      KafkaTemplate -->|"publishes to news-topic"| Broker
      KafkaTemplate -->|"publishes to alert-topic"| Broker
      Broker -->|"hosts"| NewsTopic
      Broker -->|"hosts"| AlertTopic
      NewsTopic -->|"delivers messages"| NewsListener
      AlertTopic -->|"delivers messages"| AlertListener
  ```

- ### [spring-cloud-stream](https://github.com/ivangfr/spring-cloud-stream-kafka-multi-topics/tree/master/spring-cloud-stream#spring-cloud-stream-kafka-multi-topics)

  ```mermaid
  flowchart LR
      subgraph users ["Users"]
          HTTP["REST Clients"]
      end

      subgraph producer ["producer-cloud-stream\n(Spring Boot)"]
          RestCtrl["NewsController / AlertController\n/api/news, /api/alerts"]
          StreamBridge["StreamBridge\nnews-out-0, alert-out-0"]
      end

      subgraph kafka ["Kafka"]
          Broker["Kafka Broker\nkafka:9092 / localhost:29092"]
          NewsTopic["spring.cloud.stream.news\nTopic"]
          AlertTopic["spring.cloud.stream.alert\nTopic"]
      end

      subgraph consumer ["consumer-cloud-stream\n(Spring Boot)"]
          NewsFunction["news()\nnews-in-0 / newsConsumerGroup"]
          AlertFunction["alert()\nalert-in-0 / alertConsumerGroup"]
      end

      HTTP -->|"POST /api/news\nPOST /api/alerts"| RestCtrl
      RestCtrl -->|"sends news"| StreamBridge
      RestCtrl -->|"sends alert"| StreamBridge
      StreamBridge -->|"publishes via Kafka Binder"| Broker
      Broker -->|"hosts"| NewsTopic
      Broker -->|"hosts"| AlertTopic
      NewsTopic -->|"delivers messages"| NewsFunction
      AlertTopic -->|"delivers messages"| AlertFunction
  ```

## Prerequisites

- [`Java 25`](https://www.oracle.com/java/technologies/downloads/#java25) or higher.
- A containerization tool (e.g., [`Docker`](https://www.docker.com), [`Podman`](https://podman.io), etc.)

## Start Environment

- Open a terminal and inside the `spring-cloud-stream-kafka-multi-topics` root folder run:
  ```bash
  docker compose up -d
  ```

- Wait for Docker containers to be up and running. To check, run:
  ```bash
  docker ps -a
  ```

- Create the Kafka topics used by the applications:
  ```bash
  ./create-kafka-topics.sh
  ```

## Useful Links

- **Kafdrop**

  `Kafdrop` can be accessed at http://localhost:9000

## Shutdown

To stop and remove Compose containers, networks and volumes, in a terminal, navigate to the `spring-cloud-stream-kafka-multi-topics` folder, and run the command below:
```bash
docker compose down -v
```

## Cleanup

To remove the Docker images created by this project, in a terminal, inside the `spring-cloud-stream-kafka-multi-topics` root folder, run the following script:
```bash
./remove-docker-images.sh
```

## Support

If you find this useful, consider buying me a coffee:

<a href="https://buymeacoffee.com/ivan.franchin"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50"></a>

## License

This project is licensed under the [MIT License](./LICENSE).
