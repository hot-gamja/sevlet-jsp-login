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
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 로그인 처리 서블릿
 */
@WebServlet("/member/login")
public class LoginServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);
    private final MemberService memberService = new MemberService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 로그인 페이지로 포워딩
        request.getRequestDispatcher("/WEB-INF/views/member/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // JSON 응답을 위한 설정
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String loginId = request.getParameter("loginId");
        String password = request.getParameter("password");

        try {
            // 로그인 처리
            MemberVO member = memberService.login(loginId, password);

            // 로그인 성공 - 세션에 사용자 정보 저장
            HttpSession session = request.getSession();
            session.setAttribute("loginMember", member);

            logger.info("로그인 성공: {}", loginId);

            // JSON 성공 응답
            response.getWriter().write("{\"success\": true}");
        } catch (IllegalArgumentException e) {
            // 입력값 검증 실패
            logger.warn("로그인 실패: {}", e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            // 기타 오류
            logger.error("로그인 처리 중 오류 발생", e);
            response.getWriter().write("{\"success\": false, \"message\": \"로그인 처리 중 오류가 발생했습니다.\"}");
        }
    }
}
