# Alertas de Vencimento

![CI](https://github.com/BrunoMoreno1702/alertas-vencimento/actions/workflows/ci.yml/badge.svg)

Sistema que acompanha contas a pagar e gera alertas de vencimento de forma assíncrona via RabbitMQ, com retentativa, fila de erro e reprocessamento sem duplicar notificação.

> 🚧 **Projeto em andamento.**
> - ✅ **Parte 1:** back-end (Java 17 + Spring Boot 3, PostgreSQL, RabbitMQ, testes)
> - ⏳ **Parte 2:** front-end em Angular

## Stack

Java 17 · Spring Boot 3 · PostgreSQL 16 · RabbitMQ 3 · Swagger (springdoc) · JUnit 5 + Mockito · Docker Compose · GitHub Actions

## Como funciona

1. Um job (todo dia às 8h, ou pelo endpoint manual) encontra as contas vencendo ou atrasadas e publica uma mensagem para cada uma.
2. Um consumidor lê a fila e cria a notificação. A mesma conta no mesmo dia nunca gera dois alertas.
3. Se o processamento falhar, ele é tentado de novo 3 vezes. Depois disso, a mensagem vai para uma fila de erro e fica salva para ser reprocessada.

## Como rodar

Pré-requisitos: Docker e JDK 17.

```bash
docker compose up -d
cd backend
./mvnw spring-boot:run      # no Windows: .\mvnw.cmd spring-boot:run
```

> O RabbitMQ leva uns 15 segundos para subir. Se o back-end mostrar erro de conexão logo no começo, ele reconecta sozinho.

- Swagger: http://localhost:8080/swagger-ui.html
- RabbitMQ: http://localhost:15672 (guest/guest)

## Testes

```bash
cd backend
./mvnw test
```
