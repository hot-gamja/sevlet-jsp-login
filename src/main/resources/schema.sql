-- PostgreSQL 데이터베이스 스키마
-- 오목 게임 테이블 정의

-- 데이터베이스 생성 (필요시)
-- CREATE DATABASE omok_db;

-- 회원 테이블
CREATE TABLE IF NOT EXISTS members (
    member_id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) NOT NULL,
    win_count INTEGER DEFAULT 0,
    lose_count INTEGER DEFAULT 0,
    draw_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- 회원 테이블 인덱스
CREATE INDEX idx_members_username ON members(username);
CREATE INDEX idx_members_nickname ON members(nickname);

-- 게임 테이블
CREATE TABLE IF NOT EXISTS games (
    game_id BIGSERIAL PRIMARY KEY,
    player1_id BIGINT NOT NULL REFERENCES members(member_id) ON DELETE CASCADE,
    player2_id BIGINT REFERENCES members(member_id) ON DELETE SET NULL,
    winner_id BIGINT REFERENCES members(member_id) ON DELETE SET NULL,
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
    player_id BIGINT NOT NULL REFERENCES members(member_id) ON DELETE CASCADE,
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
    member_id BIGINT NOT NULL REFERENCES members(member_id) ON DELETE CASCADE,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 채팅 메시지 인덱스
CREATE INDEX idx_chat_messages_game ON chat_messages(game_id);

-- 샘플 데이터 삽입 (테스트용)
-- 비밀번호는 실제로는 암호화해서 저장해야 함
INSERT INTO members (username, password, nickname, email, win_count, lose_count, draw_count)
VALUES
    ('test1', 'password123', 'Player1', 'test1@example.com', 10, 5, 2),
    ('test2', 'password123', 'Player2', 'test2@example.com', 8, 7, 3),
    ('test3', 'password123', 'Player3', 'test3@example.com', 15, 3, 1)
ON CONFLICT (username) DO NOTHING;

-- 회원 통계 뷰 (선택사항)
CREATE OR REPLACE VIEW member_stats AS
SELECT
    m.member_id,
    m.username,
    m.nickname,
    m.win_count,
    m.lose_count,
    m.draw_count,
    (m.win_count + m.lose_count + m.draw_count) AS total_games,
    CASE
        WHEN (m.win_count + m.lose_count + m.draw_count) = 0 THEN 0
        ELSE ROUND((m.win_count::NUMERIC / (m.win_count + m.lose_count + m.draw_count)) * 100, 2)
    END AS win_rate
FROM members m
ORDER BY win_rate DESC, m.win_count DESC;

-- 게임 통계 뷰 (선택사항)
CREATE OR REPLACE VIEW game_statistics AS
SELECT
    g.game_id,
    g.game_status,
    p1.nickname AS player1_nickname,
    p2.nickname AS player2_nickname,
    w.nickname AS winner_nickname,
    g.created_at,
    g.finished_at,
    COUNT(gm.move_id) AS total_moves
FROM games g
LEFT JOIN members p1 ON g.player1_id = p1.member_id
LEFT JOIN members p2 ON g.player2_id = p2.member_id
LEFT JOIN members w ON g.winner_id = w.member_id
LEFT JOIN game_moves gm ON g.game_id = gm.game_id
GROUP BY g.game_id, p1.nickname, p2.nickname, w.nickname
ORDER BY g.created_at DESC;
