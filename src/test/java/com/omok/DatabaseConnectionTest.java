package com.omok;

import com.omok.common.DBUtil;
import com.omok.dao.MemberDAO;
import com.omok.dto.MemberVO;
import com.omok.service.MemberService;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * DB 연결 및 회원가입/로그인 테스트 프로그램
 * 실제 DB에 연결하여 데이터가 정상적으로 저장되고 조회되는지 확인합니다.
 */
public class DatabaseConnectionTest {

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("DB 연결 및 회원가입/로그인 통합 테스트");
        System.out.println("=".repeat(60));

        // 1. DB 연결 테스트
        testDatabaseConnection();

        // 2. Members 테이블 구조 확인
        checkMembersTableStructure();

        // 3. 회원가입 테스트
        testMemberRegistration();

        // 4. 로그인 테스트
        testMemberLogin();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("모든 테스트 완료");
        System.out.println("=".repeat(60));
    }

    /**
     * 1. DB 연결 테스트
     */
    private static void testDatabaseConnection() {
        System.out.println("\n[1] DB 연결 테스트");
        System.out.println("-".repeat(60));

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DatabaseMetaData metaData = conn.getMetaData();

            System.out.println("✓ DB 연결 성공!");
            System.out.println("  - DB URL: " + metaData.getURL());
            System.out.println("  - DB 사용자: " + metaData.getUserName());
            System.out.println("  - DB 제품: " + metaData.getDatabaseProductName());
            System.out.println("  - DB 버전: " + metaData.getDatabaseProductVersion());
            System.out.println("  - JDBC 드라이버: " + metaData.getDriverName());
            System.out.println("  - JDBC 버전: " + metaData.getDriverVersion());

        } catch (Exception e) {
            System.err.println("✗ DB 연결 실패!");
            e.printStackTrace();
        } finally {
            DBUtil.close(conn);
        }
    }

    /**
     * 2. Members 테이블 구조 확인
     */
    private static void checkMembersTableStructure() {
        System.out.println("\n[2] Members 테이블 구조 확인");
        System.out.println("-".repeat(60));

        Connection conn = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            DatabaseMetaData metaData = conn.getMetaData();

            // 테이블 존재 확인
            rs = metaData.getTables(null, null, "members", null);
            if (rs.next()) {
                System.out.println("✓ members 테이블 존재 확인");
            } else {
                System.out.println("✗ members 테이블이 존재하지 않습니다!");
                return;
            }
            rs.close();

            // 컬럼 정보 조회
            System.out.println("\n  컬럼 정보:");
            rs = metaData.getColumns(null, null, "members", null);
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String columnType = rs.getString("TYPE_NAME");
                int columnSize = rs.getInt("COLUMN_SIZE");
                String nullable = rs.getString("IS_NULLABLE");

                System.out.printf("    - %-15s : %-15s (크기: %d, NULL: %s)%n",
                    columnName, columnType, columnSize, nullable);
            }

            // 테이블의 실제 데이터 개수 확인
            Statement stmt = conn.createStatement();
            ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) FROM members");
            if (countRs.next()) {
                System.out.println("\n  현재 저장된 회원 수: " + countRs.getInt(1));
            }
            countRs.close();
            stmt.close();

        } catch (Exception e) {
            System.err.println("✗ 테이블 구조 확인 실패!");
            e.printStackTrace();
        } finally {
            if (rs != null) {
                try { rs.close(); } catch (Exception e) {}
            }
            DBUtil.close(conn);
        }
    }

    /**
     * 3. 회원가입 테스트
     */
    private static void testMemberRegistration() {
        System.out.println("\n[3] 회원가입 테스트");
        System.out.println("-".repeat(60));

        try {
            MemberService memberService = new MemberService();

            // 테스트 회원 정보 (타임스탬프를 추가하여 중복 방지)
            String timestamp = String.valueOf(System.currentTimeMillis());
            String testUsername = "testuser_" + timestamp;
            String testPassword = "test1234";
            String testName = "테스트사용자";
            String testEmail = "test_" + timestamp + "@example.com";

            System.out.println("  회원 정보:");
            System.out.println("    - 아이디: " + testUsername);
            System.out.println("    - 비밀번호: " + testPassword);
            System.out.println("    - 이름: " + testName);
            System.out.println("    - 이메일: " + testEmail);

            // 회원가입 시도
            boolean result = memberService.register(testUsername, testPassword, testName, testEmail);

            if (result) {
                System.out.println("\n✓ 회원가입 성공!");

                // DB에 실제로 저장되었는지 확인
                MemberDAO memberDAO = new MemberDAO();
                MemberVO savedMember = memberDAO.findByLoginId(testUsername);

                if (savedMember != null) {
                    System.out.println("✓ DB 저장 확인!");
                    System.out.println("  저장된 정보:");
                    System.out.println("    - ID: " + savedMember.getId());
                    System.out.println("    - 로그인 ID: " + savedMember.getLoginId());
                    System.out.println("    - 이름: " + savedMember.getName());
                    System.out.println("    - 이메일: " + savedMember.getEmail());
                    System.out.println("    - 비밀번호 해시: " + savedMember.getPassword().substring(0, 20) + "...");
                } else {
                    System.out.println("✗ DB 저장 확인 실패!");
                }

            } else {
                System.out.println("✗ 회원가입 실패!");
            }

        } catch (IllegalArgumentException e) {
            System.err.println("✗ 회원가입 실패: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("✗ 회원가입 중 오류 발생!");
            e.printStackTrace();
        }
    }

    /**
     * 4. 로그인 테스트
     */
    private static void testMemberLogin() {
        System.out.println("\n[4] 로그인 테스트");
        System.out.println("-".repeat(60));

        try {
            MemberService memberService = new MemberService();
            MemberDAO memberDAO = new MemberDAO();

            // 먼저 테스트용 회원 생성
            String timestamp = String.valueOf(System.currentTimeMillis());
            String loginId = "logintest_" + timestamp;
            String password = "test1234";
            String name = "로그인테스트";
            String email = "logintest_" + timestamp + "@example.com";

            System.out.println("  [4-1] 테스트 계정 생성");
            memberService.register(loginId, password, name, email);
            System.out.println("    ✓ 테스트 계정 생성 완료: " + loginId);

            // 정상 로그인 테스트
            System.out.println("\n  [4-2] 정상 로그인 테스트");
            try {
                MemberVO loginMember = memberService.login(loginId, password);
                System.out.println("    ✓ 로그인 성공!");
                System.out.println("      - 로그인 ID: " + loginMember.getLoginId());
                System.out.println("      - 이름: " + loginMember.getName());
                System.out.println("      - 이메일: " + loginMember.getEmail());
                System.out.println("      - 비밀번호: " + (loginMember.getPassword() == null ? "null (보안상 제거됨)" : "존재"));
            } catch (Exception e) {
                System.err.println("    ✗ 로그인 실패: " + e.getMessage());
            }

            // 잘못된 비밀번호 테스트
            System.out.println("\n  [4-3] 잘못된 비밀번호 테스트");
            try {
                memberService.login(loginId, "wrongpassword");
                System.err.println("    ✗ 잘못된 비밀번호로 로그인 성공 (보안 문제!)");
            } catch (IllegalArgumentException e) {
                System.out.println("    ✓ 예상된 오류: " + e.getMessage());
            }

            // 존재하지 않는 아이디 테스트
            System.out.println("\n  [4-4] 존재하지 않는 아이디 테스트");
            try {
                memberService.login("nonexistent_user", password);
                System.err.println("    ✗ 존재하지 않는 아이디로 로그인 성공 (보안 문제!)");
            } catch (IllegalArgumentException e) {
                System.out.println("    ✓ 예상된 오류: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("✗ 로그인 테스트 중 오류 발생!");
            e.printStackTrace();
        }
    }
}
