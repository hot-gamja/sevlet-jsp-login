# 오목 게임 (Omok Game)

Java 17 + Servlet + JSP 기반의 웹 오목 게임 프로젝트입니다.

## 기술 스택

- **Java**: 17
- **Servlet**: 4.0.1 (javax.servlet)
- **JSP**: 2.3.3
- **Tomcat**: 9.x
- **Database**: PostgreSQL 42.7.1
- **Build Tool**: Maven
- **Logging**: SLF4J + Logback

## 프로젝트 구조

```
omok-game/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── omok/
│   │   │           ├── common/          # 공통 유틸리티
│   │   │           │   └── DBUtil.java
│   │   │           ├── member/          # 회원 관리
│   │   │           │   ├── MemberVO.java
│   │   │           │   ├── MemberDAO.java
│   │   │           │   ├── LoginServlet.java
│   │   │           │   ├── RegisterServlet.java
│   │   │           │   └── LogoutServlet.java
│   │   │           ├── filter/          # 필터
│   │   │           │   ├── CharacterEncodingFilter.java
│   │   │           │   └── AuthenticationFilter.java
│   │   │           └── game/            # 게임 로직 (추후 구현)
│   │   ├── resources/
│   │   │   ├── db.properties           # DB 연결 설정
│   │   │   └── schema.sql              # DB 스키마
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml
│   │       │   └── views/
│   │       │       ├── member/         # 회원 관련 JSP
│   │       │       ├── game/           # 게임 관련 JSP
│   │       │       └── error/          # 에러 페이지
│   │       ├── css/
│   │       │   └── style.css
│   │       ├── js/
│   │       ├── images/
│   │       └── index.jsp
│   └── test/
│       └── java/
└── pom.xml
```

## 설치 및 실행

### 1. 사전 요구사항

- JDK 17 이상
- Apache Tomcat 9.x
- PostgreSQL 12 이상
- Maven 3.6 이상

### 2. 데이터베이스 설정

PostgreSQL에 데이터베이스를 생성하고 스키마를 적용합니다.

```bash
# PostgreSQL 접속
psql -U postgres

# 데이터베이스 생성
CREATE DATABASE omok_db;

# 사용자 생성 및 권한 부여
CREATE USER omok_user WITH PASSWORD 'omok_password';
GRANT ALL PRIVILEGES ON DATABASE omok_db TO omok_user;

# 데이터베이스에 연결
\c omok_db

# 스키마 적용
\i src/main/resources/schema.sql
```

### 3. DB 연결 설정

`src/main/resources/db.properties` 파일을 실제 환경에 맞게 수정합니다.

```properties
db.url=jdbc:postgresql://localhost:5432/omok_db
db.username=omok_user
db.password=omok_password
```

### 4. 빌드 및 배포

```bash
# Maven 빌드
mvn clean package

# WAR 파일이 target/omok-game.war에 생성됩니다.
# Tomcat의 webapps 디렉토리에 복사하거나,
# Tomcat Manager를 통해 배포합니다.
```

### 5. 로컬 테스트 (Tomcat Maven Plugin 사용)

```bash
# Maven Tomcat 플러그인으로 실행
mvn tomcat7:run

# 브라우저에서 접속
# http://localhost:8080/omok
```

## 주요 기능

### 구현 완료
- [x] 회원가입 및 로그인
- [x] 세션 관리
- [x] 인증 필터
- [x] 문자 인코딩 필터 (UTF-8)
- [x] 데이터베이스 연동 (PostgreSQL)
- [x] 회원 정보 관리

### 구현 예정
- [ ] 오목 게임 로직
- [ ] 실시간 대전 기능 (WebSocket)
- [ ] 게임 기록 저장 및 조회
- [ ] 랭킹 시스템
- [ ] 채팅 기능

## 데이터베이스 스키마

### members (회원)
- member_id: 회원 ID (PK)
- username: 로그인 아이디
- password: 비밀번호
- nickname: 닉네임
- email: 이메일
- win_count: 승리 횟수
- lose_count: 패배 횟수
- draw_count: 무승부 횟수
- created_at: 가입일
- updated_at: 수정일

### games (게임)
- game_id: 게임 ID (PK)
- player1_id: 플레이어 1 (FK)
- player2_id: 플레이어 2 (FK)
- winner_id: 승자 (FK)
- game_status: 게임 상태
- board_size: 바둑판 크기
- created_at: 생성일
- started_at: 시작일
- finished_at: 종료일

### game_moves (게임 이동 기록)
- move_id: 이동 ID (PK)
- game_id: 게임 ID (FK)
- player_id: 플레이어 ID (FK)
- move_number: 이동 번호
- x_position: X 좌표
- y_position: Y 좌표
- created_at: 생성일

## API 엔드포인트

### 회원 관리
- `GET /member/login` - 로그인 페이지
- `POST /member/login` - 로그인 처리
- `GET /member/register` - 회원가입 페이지
- `POST /member/register` - 회원가입 처리
- `GET /member/logout` - 로그아웃

### 게임 (구현 예정)
- `GET /game/create` - 게임 생성
- `GET /game/list` - 게임 목록
- `GET /game/play/{gameId}` - 게임 플레이
- `GET /game/ranking` - 랭킹

## 개발 참고사항

### 보안
- 비밀번호는 실제 운영 환경에서는 반드시 암호화(BCrypt, PBKDF2 등)해서 저장해야 합니다.
- SQL Injection 방지를 위해 PreparedStatement를 사용합니다.
- XSS 방지를 위해 사용자 입력값을 적절히 검증하고 이스케이프합니다.

### 세션 관리
- 세션 타임아웃: 30분
- HttpOnly 쿠키 사용으로 XSS 공격 방지

### 로깅
- SLF4J + Logback을 사용한 로깅
- 로그 레벨: DEBUG, INFO, WARN, ERROR
- 로그 파일은 `logs/` 디렉토리에 저장

## 라이선스

이 프로젝트는 교육 목적으로 제작되었습니다.

## 문의

프로젝트에 대한 문의사항이나 버그 리포트는 이슈로 등록해주세요.
