-- Recriado a cada start para a demo sempre começar do zero
-- (as datas dos dados de exemplo são relativas ao dia de hoje).
DROP TABLE IF EXISTS falha_processamento;
DROP TABLE IF EXISTS notificacao;
DROP TABLE IF EXISTS conta;

CREATE TABLE conta (
    id          BIGSERIAL PRIMARY KEY,
    descricao   VARCHAR(120)   NOT NULL,
    valor       NUMERIC(12, 2) NOT NULL CHECK (valor > 0),
    vencimento  DATE           NOT NULL,
    paga        BOOLEAN        NOT NULL DEFAULT FALSE,
    forcar_erro BOOLEAN        NOT NULL DEFAULT FALSE -- só para a demo de falha
);

CREATE TABLE notificacao (
    id              BIGSERIAL PRIMARY KEY,
    conta_id        BIGINT       NOT NULL REFERENCES conta (id),
    data_referencia DATE         NOT NULL,
    mensagem        VARCHAR(255) NOT NULL,
    criada_em       TIMESTAMP    NOT NULL,
    -- garante a idempotência: no máximo 1 alerta por conta por dia
    CONSTRAINT uk_notificacao_conta_dia UNIQUE (conta_id, data_referencia)
);

CREATE TABLE falha_processamento (
    id        BIGSERIAL PRIMARY KEY,
    conta_id  BIGINT       NOT NULL,
    payload   TEXT         NOT NULL,
    erro      VARCHAR(500),
    status    VARCHAR(20)  NOT NULL,
    criada_em TIMESTAMP    NOT NULL
);
