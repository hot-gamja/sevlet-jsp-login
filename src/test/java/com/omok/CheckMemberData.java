package com.omok;

import com.omok.common.DBUtil;
import java.sql.*;
import java.security.MessageDigest;

public class CheckMemberData {
    private static final String SALT = "SOME_FIXED_SALT_FOR_OMOK_MINI_PROJECT";

    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("=== members 테이블 데이터 확인 ===");
            ResultSet rs = stmt.executeQuery(
                "SELECT id, login_id, password, name, email FROM members ORDER BY created_at DESC"
            );

            while(rs.next()) {
                System.out.println("\n회원 정보:");
                System.out.println("  ID: " + rs.getLong("id"));
                System.out.println("  로그인ID: " + rs.getString("login_id"));
                System.out.println("  비밀번호: " + rs.getString("password"));
                System.out.println("  이름: " + rs.getString("name"));
                System.out.println("  이메일: " + rs.getString("email"));

                // test4 계정인 경우 해시값 검증
                if ("test4".equals(rs.getString("login_id"))) {
                    String dbPassword = rs.getString("password");
                    String hashedTest4 = hashPassword("test4");

                    System.out.println("\n[test4 계정 검증]");
                    System.out.println("  DB 저장값: " + dbPassword);
                    System.out.println("  'test4' 해싱: " + hashedTest4);
                    System.out.println("  일치 여부: " + dbPassword.equals(hashedTest4));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String hashPassword(String plainPassword) {
        try {
            String salted = SALT + plainPassword;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(salted.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
