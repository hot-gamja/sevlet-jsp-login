package com.omok.common;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 데이터베이스 연결 및 자원 관리 유틸리티 클래스
 * db.properties 파일에서 DB 연결 정보를 읽어옵니다.
 */
public class DBUtil {
    private static final Logger logger = LoggerFactory.getLogger(DBUtil.class);

    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;

    // 정적 초기화 블록: 클래스 로딩 시 db.properties 파일을 읽어 DB 연결 정보 설정
    static {
        try {
            // db.properties 파일 로드
            Properties props = new Properties();
            InputStream is = DBUtil.class.getClassLoader()
                    .getResourceAsStream("db.properties");

            if (is == null) {
                throw new IOException("db.properties 파일을 찾을 수 없습니다.");
            }

            props.load(is);

            // DB 연결 정보 설정
            URL = props.getProperty("db.url");
            USERNAME = props.getProperty("db.username");
            PASSWORD = props.getProperty("db.password");

            // PostgreSQL JDBC 드라이버 로드
            Class.forName("org.postgresql.Driver");

            logger.info("DB 설정 로드 완료: {}", URL);

        } catch (IOException e) {
            logger.error("db.properties 파일 로드 실패", e);
            throw new ExceptionInInitializerError(e);
        } catch (ClassNotFoundException e) {
            logger.error("PostgreSQL JDBC 드라이버를 찾을 수 없습니다.", e);
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * 데이터베이스 연결을 생성하여 반환합니다.
     *
     * @return Connection 객체
     * @throws SQLException DB 연결 실패 시
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Connection 객체를 닫습니다.
     *
     * @param conn 닫을 Connection 객체
     */
    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("Connection 종료 실패", e);
            }
        }
    }

    /**
     * Statement 객체를 닫습니다.
     *
     * @param stmt 닫을 Statement 객체
     */
    public static void close(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                logger.error("Statement 종료 실패", e);
            }
        }
    }

    /**
     * ResultSet 객체를 닫습니다.
     *
     * @param rs 닫을 ResultSet 객체
     */
    public static void close(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.error("ResultSet 종료 실패", e);
            }
        }
    }

    /**
     * Connection, Statement, ResultSet을 모두 닫습니다.
     *
     * @param conn Connection 객체
     * @param stmt Statement 객체
     * @param rs ResultSet 객체
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        close(rs);
        close(stmt);
        close(conn);
    }

    /**
     * Connection, Statement를 닫습니다.
     *
     * @param conn Connection 객체
     * @param stmt Statement 객체
     */
    public static void close(Connection conn, Statement stmt) {
        close(stmt);
        close(conn);
    }

    /**
     * 트랜잭션 커밋
     *
     * @param conn Connection 객체
     */
    public static void commit(Connection conn) {
        if (conn != null) {
            try {
                conn.commit();
            } catch (SQLException e) {
                logger.error("커밋 실패", e);
            }
        }
    }

    /**
     * 트랜잭션 롤백
     *
     * @param conn Connection 객체
     */
    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                logger.error("롤백 실패", e);
            }
        }
    }
}
