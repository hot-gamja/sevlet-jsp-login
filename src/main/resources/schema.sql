-- PostgreSQL 데이터베이스 스키마
-- 오목 게임 테이블 정의

-- 데이터베이스 생성 (필요시)
-- CREATE DATABASE omok_db;

-- 회원 테이블
CREATE TABLE IF NOT EXISTS members (
    id BIGSERIAL PRIMARY KEY,
    login_id VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 회원 테이블 인덱스
CREATE INDEX idx_members_login_id ON members(login_id);

-- 게임 테이블
CREATE TABLE IF NOT EXISTS games (
    game_id BIGSERIAL PRIMARY KEY,
    player1_id BIGINT NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    player2_id BIGINT REFERENCES members(id) ON DELETE SET NULL,
    winner_id BIGINT REFERENCES members(id) ON DELETE SET NULL,
    game_status VARCHAR(20) DEFAULT 'WAITING', -- WAITING, PLAYING, FINISHED
    board_size INTEGER DEFAULT 15,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    finished_at TIMESTAMP
);

-- 게임 테이블 인덱스
CREATE INDEX idx_games_player1 ON games(player1_id);
CREATE INDEX idx_games_player2 ON games(player2_id);
CREATE INDEX idx_games_status ON games(game_status);

-- 게임 이동 기록 테이블
CREATE TABLE IF NOT EXISTS game_moves (
    move_id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(game_id) ON DELETE CASCADE,
    player_id BIGINT NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    move_number INTEGER NOT NULL,
    x_position INTEGER NOT NULL,
    y_position INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 게임 이동 기록 인덱스
CREATE INDEX idx_game_moves_game ON game_moves(game_id);
CREATE INDEX idx_game_moves_player ON game_moves(player_id);

-- 채팅 메시지 테이블 (선택사항)
CREATE TABLE IF NOT EXISTS chat_messages (
    message_id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(game_id) ON DELETE CASCADE,
    member_id BIGINT NOT NULL REFERENCES members(id) ON DELETE CASCADE,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 채팅 메시지 인덱스
CREATE INDEX idx_chat_messages_game ON chat_messages(game_id);

-- 샘플 데이터 삽입 (테스트용)
-- 비밀번호는 실제로는 암호화해서 저장해야 함
INSERT INTO members (login_id, password, name, email)
VALUES
    ('test1', 'password123', 'Player1', 'test1@example.com'),
    ('test2', 'password123', 'Player2', 'test2@example.com'),
    ('test3', 'password123', 'Player3', 'test3@example.com')
ON CONFLICT (login_id) DO NOTHING;

