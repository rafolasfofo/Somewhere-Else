-- ============================================
-- SOMEWHERE ELSE
-- SCRIPT DE CRIAÇÃO DO BANCO DE DADOS
-- ============================================

BEGIN;

-- JOGADORES

CREATE TABLE IF NOT EXISTS jogadores (

    id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    nome VARCHAR(40) NOT NULL UNIQUE
        CHECK (btrim(nome) <> ''),

    pontos INTEGER NOT NULL DEFAULT 0
        CHECK (pontos >= 0)
);

-- PARTIDAS

CREATE TABLE IF NOT EXISTS partidas (

    id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    jogador_id BIGINT NOT NULL
        REFERENCES jogadores(id),

    pontuacao INTEGER NOT NULL
        CHECK (pontuacao >= 0),

    fim TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE partidas
ADD COLUMN IF NOT EXISTS codigo UUID UNIQUE;

-- UPGRADES

CREATE TABLE IF NOT EXISTS upgrades (

    id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    nome VARCHAR(60) NOT NULL UNIQUE,

    custo INTEGER NOT NULL
        CHECK (custo > 0)
);

-- UPGRADES ADQUIRIDOS

CREATE TABLE IF NOT EXISTS upgrades_jogador (

    jogador_id BIGINT REFERENCES jogadores(id),

    upgrade_id BIGINT REFERENCES upgrades(id),

    PRIMARY KEY (jogador_id, upgrade_id)
);

-- RANKING

CREATE OR REPLACE VIEW ranking AS

SELECT

    j.id,

    j.nome,

    MAX(p.pontuacao) AS recorde

FROM jogadores j

JOIN partidas p ON p.jogador_id = j.id

GROUP BY j.id, j.nome;

-- MELHORIAS PERMANENTES

INSERT INTO upgrades (nome, custo)

VALUES

    ('Sementes extras', 100),

    ('Despensa abastecida', 150),

    ('Herança familiar', 250),

    ('Reserva de materiais', 300)

ON CONFLICT (nome) DO NOTHING;

COMMIT;