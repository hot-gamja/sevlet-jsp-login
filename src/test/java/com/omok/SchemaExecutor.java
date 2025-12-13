package com.omok;

import com.omok.common.DBUtil;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * 데이터베이스 스키마를 실행하는 유틸리티
 */
public class SchemaExecutor {

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("데이터베이스 스키마 실행");
        System.out.println("=".repeat(60));

        Connection conn = null;
        Statement stmt = null;

        try {
            // schema.sql 파일 읽기
            InputStream is = SchemaExecutor.class.getClassLoader()
                    .getResourceAsStream("schema.sql");

            if (is == null) {
                System.err.println("✗ schema.sql 파일을 찾을 수 없습니다.");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String sql = reader.lines().collect(Collectors.joining("\n"));
            reader.close();

            System.out.println("✓ schema.sql 파일 읽기 완료");
            System.out.println();

            // DB 연결
            conn = DBUtil.getConnection();
            System.out.println("✓ DB 연결 성공");
            System.out.println();

            // SQL 실행
            stmt = conn.createStatement();

            // SQL 파싱: 주석 제거 및 명령문 분리
            StringBuilder currentStatement = new StringBuilder();
            int successCount = 0;
            int skipCount = 0;

            String[] lines = sql.split("\n");
            for (String line : lines) {
                String trimmed = line.trim();

                // 주석 라인 건너뛰기
                if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                    continue;
                }

                currentStatement.append(line).append("\n");

                // 세미콜론으로 끝나면 실행
                if (trimmed.endsWith(";")) {
                    String sqlToExecute = currentStatement.toString().trim();
                    if (!sqlToExecute.isEmpty()) {
                        try {
                            stmt.execute(sqlToExecute);

                            // 실행한 SQL의 첫 줄만 출력
                            String firstLine = sqlToExecute.split("\n")[0].trim();
                            if (firstLine.length() > 60) {
                                firstLine = firstLine.substring(0, 57) + "...";
                            }
                            System.out.println("✓ " + firstLine);
                            successCount++;
                        } catch (Exception e) {
                            // 이미 존재하는 객체 에러는 무시
                            if (e.getMessage().contains("already exists") ||
                                e.getMessage().contains("duplicate key")) {
                                String firstLine = sqlToExecute.split("\n")[0].trim();
                                if (firstLine.length() > 50) {
                                    firstLine = firstLine.substring(0, 47) + "...";
                                }
                                System.out.println("⊘ " + firstLine + " (이미 존재)");
                                skipCount++;
                            } else {
                                String firstLine = sqlToExecute.split("\n")[0].trim();
                                if (firstLine.length() > 50) {
                                    firstLine = firstLine.substring(0, 47) + "...";
                                }
                                System.err.println("✗ " + firstLine);
                                System.err.println("  에러: " + e.getMessage());
                            }
                        }
                    }
                    currentStatement = new StringBuilder();
                }
            }

            System.out.println();
            System.out.println("=".repeat(60));
            System.out.println("스키마 실행 완료");
            System.out.println("  - 성공: " + successCount + "개");
            System.out.println("  - 건너뜀: " + skipCount + "개 (이미 존재)");
            System.out.println("=".repeat(60));

        } catch (Exception e) {
            System.err.println("✗ 스키마 실행 중 오류 발생!");
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, stmt);
        }
    }
}
