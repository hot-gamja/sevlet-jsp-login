package com.omok.servlet.member;

import com.omok.dto.MemberVO;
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
 * 로그아웃 처리 서블릿
 */
@WebServlet("/member/logout")
public class LogoutServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LogoutServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String loginId = null;

        if (session != null) {
            MemberVO loginMember = (MemberVO) session.getAttribute("loginMember");
            if (loginMember != null) {
                loginId = loginMember.getLoginId();
            }
            session.invalidate();
            logger.info("로그아웃 성공: {}", loginId);
        }

        // JSON 응답 또는 리다이렉트
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("application/json")) {
            // JSON 응답
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"success\": true, \"message\": \"로그아웃 되었습니다.\"}");
        } else {
            // 메인 페이지로 리다이렉트
            response.sendRedirect(request.getContextPath() + "/");
        }
    }
}
