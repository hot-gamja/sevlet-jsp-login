package com.omok;

import com.omok.common.DBUtil;
import java.sql.*;

public class FullDBCheck {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("=".repeat(60));
            System.out.println("PostgreSQL 데이터베이스 전체 확인");
            System.out.println("=".repeat(60));

            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("DB URL: " + metaData.getURL());
            System.out.println("DB 사용자: " + metaData.getUserName());
            System.out.println("DB 제품: " + metaData.getDatabaseProductName());
            System.out.println();

            // 1. 모든 테이블 확인
            System.out.println("=== 1. 전체 테이블 목록 ===");
            ResultSet rs = stmt.executeQuery(
                "SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = 'public' ORDER BY table_name"
            );

            int tableCount = 0;
            while(rs.next()) {
                System.out.println("  ✓ " + rs.getString(1));
                tableCount++;
            }
            System.out.println("총 테이블 수: " + tableCount);
            rs.close();

            // 2. members 테이블 상세 정보
            System.out.println("\n=== 2. members 테이블 컬럼 정보 ===");
            rs = stmt.executeQuery(
                "SELECT column_name, data_type, character_maximum_length, is_nullable " +
                "FROM information_schema.columns " +
                "WHERE table_name = 'members' ORDER BY ordinal_position"
            );

            while(rs.next()) {
                String colName = rs.getString(1);
                String dataType = rs.getString(2);
                String maxLen = rs.getString(3);
                String nullable = rs.getString(4);
                System.out.printf("  - %-15s : %-20s (길이: %-5s, NULL: %s)%n",
                    colName, dataType, maxLen != null ? maxLen : "N/A", nullable);
            }
            rs.close();

            // 3. members 테이블 데이터 확인
            System.out.println("\n=== 3. members 테이블 저장된 데이터 ===");
            rs = stmt.executeQuery("SELECT id, login_id, name, email, created_at FROM members ORDER BY id");

            int memberCount = 0;
            while(rs.next()) {
                System.out.printf("  ID: %d | 로그인ID: %s | 이름: %s | 이메일: %s | 생성일: %s%n",
                    rs.getLong("id"),
                    rs.getString("login_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getTimestamp("created_at"));
                memberCount++;
            }
            System.out.println("총 회원 수: " + memberCount);
            rs.close();

            // 4. 인덱스 확인
            System.out.println("\n=== 4. members 테이블 인덱스 ===");
            rs = stmt.executeQuery(
                "SELECT indexname, indexdef FROM pg_indexes " +
                "WHERE tablename = 'members' ORDER BY indexname"
            );

            while(rs.next()) {
                System.out.println("  ✓ " + rs.getString("indexname"));
                System.out.println("    " + rs.getString("indexdef"));
            }
            rs.close();

            System.out.println("\n" + "=".repeat(60));
            System.out.println("DB 확인 완료");
            System.out.println("=".repeat(60));

        } catch (Exception e) {
            System.err.println("❌ DB 확인 중 오류 발생!");
            e.printStackTrace();
        }
    }
}
