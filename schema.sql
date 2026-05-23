-- 1. Players table
CREATE TABLE IF NOT EXISTS players (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_players_username ON players(username);


-- 2. Match history table
CREATE TABLE IF NOT EXISTS match_history (
    id              SERIAL PRIMARY KEY,
    player_id       INTEGER NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    wpm             INTEGER NOT NULL DEFAULT 0,
    accuracy        NUMERIC(5,2) NOT NULL DEFAULT 0.00,   -- e.g. 87.50 means 87.50%
    difficulty      VARCHAR(10) NOT NULL DEFAULT 'Easy',  -- 'Easy' | 'Medium' | 'Hard'
    words_destroyed INTEGER NOT NULL DEFAULT 0,
    words_missed    INTEGER NOT NULL DEFAULT 0,
    score           INTEGER NOT NULL DEFAULT 0,
    played_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_match_history_player ON match_history(player_id);
CREATE INDEX IF NOT EXISTS idx_match_history_played ON match_history(played_at);