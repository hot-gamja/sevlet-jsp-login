package com.omok;

import com.omok.common.DBUtil;

import java.sql.Connection;
import java.sql.Statement;

/**
 * 기존 테이블을 삭제하는 유틸리티
 */
public class DropTables {

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("기존 테이블 삭제");
        System.out.println("=".repeat(60));

        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();

            System.out.println("✓ DB 연결 성공");
            System.out.println();

            // 외래키 제약이 있는 순서대로 삭제
            String[] dropStatements = {
                "DROP VIEW IF EXISTS game_statistics CASCADE",
                "DROP VIEW IF EXISTS member_stats CASCADE",
                "DROP TABLE IF EXISTS chat_messages CASCADE",
                "DROP TABLE IF EXISTS game_moves CASCADE",
                "DROP TABLE IF EXISTS games CASCADE",
                "DROP TABLE IF EXISTS members CASCADE"
            };

            for (String sql : dropStatements) {
                try {
                    stmt.execute(sql);
                    System.out.println("✓ " + sql);
                } catch (Exception e) {
                    System.err.println("✗ " + sql);
                    System.err.println("  에러: " + e.getMessage());
                }
            }

            System.out.println();
            System.out.println("=".repeat(60));
            System.out.println("테이블 삭제 완료");
            System.out.println("=".repeat(60));

        } catch (Exception e) {
            System.err.println("✗ 테이블 삭제 중 오류 발생!");
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, stmt);
        }
    }
}
