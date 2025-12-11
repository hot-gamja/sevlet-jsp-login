
package com.omok.service;

import com.omok.dao.MemberDAO;
import com.omok.dto.MemberVO;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 회원 관련 비즈니스 로직 처리 서비스 클래스
 */
public class MemberService {
    private static final String SALT = "SOME_FIXED_SALT_FOR_OMOK_MINI_PROJECT";
    private MemberDAO memberDAO = new MemberDAO();

    /**
     * 회원가입 처리
     *
     * @param member 회원 정보
     * @throws IllegalArgumentException 아이디가 이미 존재하거나 가입 실패 시
     */
    public void join(MemberVO member) {
        // 아이디 중복 체크
        MemberVO existingMember = memberDAO.findByLoginId(member.getLoginId());
        if (existingMember != null) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 비밀번호 해싱
        String hashedPassword = hashPassword(member.getPassword());
        member.setPassword(hashedPassword);

        // 회원 정보 저장
        int result = memberDAO.insert(member);
        if (result == 0) {
            throw new IllegalArgumentException("회원가입에 실패했습니다.");
        }
    }

    /**
     * 회원가입 처리 (개별 파라미터 버전)
     *
     * @param username 로그인 ID
     * @param password 비밀번호
     * @param name 이름
     * @param email 이메일
     * @return 성공 시 true, 실패 시 false
     * @throws IllegalArgumentException 아이디가 이미 존재하거나 입력값이 유효하지 않을 때
     */
    public boolean register(String username, String password, String name, String email) {
        // 입력값 검증
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("아이디를 입력해주세요.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("비밀번호를 입력해주세요.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("이름을 입력해주세요.");
        }

        // MemberVO 생성
        MemberVO member = new MemberVO();
        member.setLoginId(username);
        member.setPassword(password);
        member.setName(name);
        member.setEmail(email);

        try {
            join(member);
            return true;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 로그인 처리
     *
     * @param loginId  로그인 ID
     * @param password 비밀번호
     * @return 로그인 성공 시 회원 정보 (비밀번호는 null 처리됨)
     * @throws IllegalArgumentException 아이디가 존재하지 않거나 비밀번호가 일치하지 않을 때
     */
    public MemberVO login(String loginId, String password) {
        // 회원 조회
        MemberVO member = memberDAO.findByLoginId(loginId);
        if (member == null) {
            throw new IllegalArgumentException("존재하지 않는 아이디입니다.");
        }

        // 비밀번호 확인
        String hashedPassword = hashPassword(password);
        if (!hashedPassword.equals(member.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        // 세션에 저장하기 전 비밀번호 제거
        member.setPassword(null);

        return member;
    }

    /**
     * SHA-256 해시 함수를 사용하여 비밀번호를 해싱 (고정 SALT 적용)
     *
     * @param plainPassword 평문 비밀번호
     * @return 해싱된 비밀번호 (16진수 문자열)
     */
    private String hashPassword(String plainPassword) {
        try {
            String salted = SALT + plainPassword;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(salted.getBytes());

            // 바이트 배열을 16진수 문자열로 변환
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 알고리즘을 찾을 수 없습니다.", e);
        }
    }
}
