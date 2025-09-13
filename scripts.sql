DROP TABLE IF EXISTS game_sessions CASCADE;
DROP TABLE IF EXISTS game_states CASCADE;
DROP TABLE IF EXISTS players CASCADE;

CREATE TABLE IF NOT EXISTS players
(
    player_id INTEGER GENERATED ALWAYS AS IDENTITY
        CONSTRAINT pk_players_id PRIMARY KEY,
    username    VARCHAR(20) NOT NULL,
    email       VARCHAR(50) NOT NULL
    CONSTRAINT check_email_format
            CHECK (email LIKE '%@%' AND email LIKE '%.com')
);

CREATE TABLE IF NOT EXISTS game_sessions
(
    game_session_id INTEGER GENERATED ALWAYS AS IDENTITY
        CONSTRAINT pk_gameSession_id PRIMARY KEY,
    player_id      INTEGER
        CONSTRAINT fk_game_session_player_id
            REFERENCES players (player_id),
    start_time     TIMESTAMP NOT NULL,
    end_time       TIMESTAMP,
    code_to_guess  VARCHAR(50) NOT NULL,
    player_win_attempt NUMERIC(1),
    final_score     NUMERIC(5),
    result         BOOLEAN
);

CREATE TABLE IF NOT EXISTS game_states (
    game_session_id INTEGER
        CONSTRAINT fk_game_state_gameSession_id
            REFERENCES game_sessions (game_session_id)
                 ON DELETE CASCADE,
    cell_id   INTEGER GENERATED ALWAYS AS IDENTITY
        CONSTRAINT pk_cell_id PRIMARY KEY,
    color        VARCHAR(8),
    correct_colors NUMERIC(1),
    correct_positions NUMERIC(1)
);
