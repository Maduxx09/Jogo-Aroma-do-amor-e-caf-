-- Aroma de Amor e Café (PostgreSQL)
-- 1) Crie o banco:  CREATE DATABASE aroma_amor_cafe;
-- 2) Abra o Query Tool DENTRO desse banco e rode este arquivo.
-- Pode rodar em cima do banco antigo: nada é apagado.

CREATE TABLE IF NOT EXISTS jogadores (
    id            SERIAL PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL UNIQUE,
    moedas        INTEGER NOT NULL DEFAULT 150 CHECK (moedas >= 0),
    dia_atual     INTEGER NOT NULL DEFAULT 1 CHECK (dia_atual >= 1),
    data_criacao  TIMESTAMP NOT NULL DEFAULT now()
);

-- uma linha para cada dia de jogo terminado
CREATE TABLE IF NOT EXISTS partidas (
    id               SERIAL PRIMARY KEY,
    id_jogador       INTEGER NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
    pontuacao        INTEGER NOT NULL,
    moedas_ganhas    INTEGER NOT NULL,
    duracao_segundos INTEGER,
    data_partida     TIMESTAMP NOT NULL DEFAULT now()
);
ALTER TABLE partidas ADD COLUMN IF NOT EXISTS dia                INTEGER NOT NULL DEFAULT 1;
ALTER TABLE partidas ADD COLUMN IF NOT EXISTS clientes_atendidos INTEGER NOT NULL DEFAULT 0;
ALTER TABLE partidas ADD COLUMN IF NOT EXISTS erros              INTEGER NOT NULL DEFAULT 0;

-- estoque de ingredientes de cada jogador
CREATE TABLE IF NOT EXISTS inventario (
    id          SERIAL PRIMARY KEY,
    id_jogador  INTEGER NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
    nome_item   VARCHAR(100) NOT NULL,
    quantidade  INTEGER NOT NULL DEFAULT 1 CHECK (quantidade >= 0),
    UNIQUE (id_jogador, nome_item)
);

-- o ranking é calculado a partir das partidas
CREATE OR REPLACE VIEW vw_ranking AS
SELECT j.nome,
       SUM(p.moedas_ganhas)      AS moedas_ganhas,
       COUNT(p.id)               AS dias,
       SUM(p.clientes_atendidos) AS clientes,
       SUM(p.erros)              AS erros
FROM jogadores j
JOIN partidas p ON p.id_jogador = j.id
GROUP BY j.id, j.nome;

CREATE INDEX IF NOT EXISTS idx_partidas_pontuacao ON partidas (pontuacao DESC);