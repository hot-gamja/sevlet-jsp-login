package com.omok.dao;

import com.omok.common.DBUtil;
import com.omok.dto.MemberVO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 회원 정보 데이터베이스 접근 클래스
 * PreparedStatement를 사용하여 SQL 인젝션을 방지합니다.
 */
public class MemberDAO {

    /**
     * 회원가입 - 새로운 회원 정보를 DB에 저장
     *
     * @param member 회원 정보
     * @return 삽입된 행의 수 (성공: 1, 실패: 0)
     */
    public int insert(MemberVO member) {
        String sql = "INSERT INTO members (login_id, password, name, email) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, member.getLoginId());
            pstmt.setString(2, member.getPassword());
            pstmt.setString(3, member.getName());
            pstmt.setString(4, member.getEmail());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 로그인 ID로 회원 조회 (로그인 및 중복 체크용)
     *
     * @param loginId 로그인 ID
     * @return 회원 정보 (없으면 null)
     */
    public MemberVO findByLoginId(String loginId) {
        String sql = "SELECT * FROM members WHERE login_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                MemberVO member = new MemberVO();
                member.setId(rs.getLong("id"));
                member.setLoginId(rs.getString("login_id"));
                member.setPassword(rs.getString("password"));
                member.setName(rs.getString("name"));
                member.setEmail(rs.getString("email"));
                return member;
            }
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }
}
