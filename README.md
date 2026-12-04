# Alertas de Vencimento

![CI](https://github.com/BrunoMoreno1702/alertas-vencimento/actions/workflows/ci.yml/badge.svg)

Projeto de estudo: um sistema que avisa quando uma conta está perto de vencer. Usei RabbitMQ para praticar mensageria, e o foco é o que acontece quando o processamento dá erro.

![Tela do painel](docs/painel.jpg)

## Stack

| Camada | Tecnologia |
|---|---|
| Back-end | Java 17, Spring Boot 3 (Web, Data JPA, AMQP, Actuator) |
| Banco | PostgreSQL 16 |
| Mensageria | RabbitMQ 3 |
| Front-end | Angular (componentes standalone), sem biblioteca de componentes |
| Testes | JUnit 5 + Mockito, Jasmine + Karma |
| Infra | Docker Compose, GitHub Actions |

## Como rodar

Pré-requisitos: Docker, JDK 17 e Node.js.

```bash
# 1. PostgreSQL e RabbitMQ
docker compose up -d

# 2. back-end (no Windows: .\mvnw.cmd spring-boot:run)
cd backend
./mvnw spring-boot:run

# 3. front-end (em outro terminal)
cd frontend
npm install
npm start
```

Abra http://localhost:4200 e clique em **Verificar vencimentos**.

- Swagger: http://localhost:8080/swagger-ui.html
- RabbitMQ: http://localhost:15672 (guest/guest)

> O banco é recriado a cada start do back-end, com 6 contas de exemplo (datas relativas a hoje). Uma delas ("Internet") está marcada para falhar, para mostrar a fila de erro.

## E se der errado?

Quando o consumidor falha, o Spring tenta de novo até 3 vezes (espera 1s, depois 2s). Se falhar nas 3, a mensagem vai para a fila de erro `contas.vencendo.dlq`, junto com o motivo, e fica salva na tabela `falha_processamento`.

Na tela, cada falha tem um botão "Reprocessar". Ele corrige a conta e publica a mensagem original de novo na fila principal.

E se a mesma mensagem chegar duas vezes? A tabela `notificacao` tem chave única `(conta_id, data_referencia)`, então a repetida é ignorada e o alerta não duplica.

## Decisões técnicas

- **RabbitMQ:** o job só publica e termina. Se o consumidor cair, as mensagens esperam na fila e nada se perde.
- **Botão de verificar:** o job roda todo dia às 8h. O botão chama o mesmo serviço, para dar pra testar na hora.
- **Status calculado, não salvo:** ele depende da data de hoje. Se eu salvasse no banco, ficaria desatualizado no dia seguinte.

## O que aprendi

- Como não perder uma mensagem quando o consumidor falha (retentativa + fila de erro).
- Que a mesma mensagem pode chegar mais de uma vez, e como evitar alerta duplicado.
- A testar código que depende da data de hoje, fixando o relógio nos testes.

## Testes

```bash
cd backend && ./mvnw test
cd frontend && npx ng test --watch=false
```

Os testes do back cobrem o cálculo de status, o job, a idempotência e o reprocessamento. Os do front cobrem o serviço HTTP, o pipe de status e a tela.
