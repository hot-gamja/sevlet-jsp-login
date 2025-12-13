package com.omok;

import com.omok.common.DBUtil;
import java.sql.*;

public class CheckTables {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("=== 데이터베이스 테이블 목록 ===");
            ResultSet rs = stmt.executeQuery(
                "SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = 'public' ORDER BY table_name"
            );

            while(rs.next()) {
                System.out.println("- " + rs.getString(1));
            }
            rs.close();

            System.out.println("\n=== members 테이블 컬럼 확인 ===");
            rs = stmt.executeQuery(
                "SELECT column_name, data_type FROM information_schema.columns " +
                "WHERE table_name = 'members' ORDER BY ordinal_position"
            );

            while(rs.next()) {
                System.out.println("- " + rs.getString(1) + " : " + rs.getString(2));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
