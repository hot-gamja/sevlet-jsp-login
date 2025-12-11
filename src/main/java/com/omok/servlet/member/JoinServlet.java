package com.omok.servlet.member;

import com.omok.dto.MemberVO;
import com.omok.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 회원가입 처리 서블릿
 */
@WebServlet("/member/join")
public class JoinServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(JoinServlet.class);
    private final MemberService memberService = new MemberService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 회원가입 페이지로 포워딩
        request.getRequestDispatcher("/WEB-INF/views/member/join.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 인코딩 설정
        request.setCharacterEncoding("UTF-8");

        // JSON 응답을 위한 설정
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String loginId = request.getParameter("loginId");
        String password = request.getParameter("password");
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        try {
            // 입력값 검증
            if (loginId == null || loginId.trim().isEmpty()) {
                response.getWriter().write("{\"success\": false, \"message\": \"아이디를 입력해주세요.\"}");
                return;
            }
            if (password == null || password.trim().isEmpty()) {
                response.getWriter().write("{\"success\": false, \"message\": \"비밀번호를 입력해주세요.\"}");
                return;
            }
            if (name == null || name.trim().isEmpty()) {
                response.getWriter().write("{\"success\": false, \"message\": \"이름을 입력해주세요.\"}");
                return;
            }
            if (email == null || email.trim().isEmpty()) {
                response.getWriter().write("{\"success\": false, \"message\": \"이메일을 입력해주세요.\"}");
                return;
            }

            // MemberVO 생성
            MemberVO member = new MemberVO();
            member.setLoginId(loginId);
            member.setPassword(password);
            member.setName(name);
            member.setEmail(email);

            // 회원가입 처리
            memberService.join(member);

            logger.info("회원가입 성공: {}", loginId);

            // JSON 성공 응답
            response.getWriter().write("{\"success\": true}");

        } catch (IllegalArgumentException e) {
            // 입력값 검증 실패 (아이디 중복 등)
            logger.warn("회원가입 실패: {}", e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            // 기타 오류
            logger.error("회원가입 처리 중 오류 발생", e);
            response.getWriter().write("{\"success\": false, \"message\": \"회원가입 처리 중 오류가 발생했습니다.\"}");
        }
    }
}
