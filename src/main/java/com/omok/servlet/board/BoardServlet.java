package com.omok.servlet.board;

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
 * 바둑(오목) 게임 페이지 서블릿
 * 로그인한 사용자만 접근 가능
 */
@WebServlet("/board")
public class BoardServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(BoardServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 세션에서 로그인 정보 확인
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loginMember") == null) {
            // 미로그인 상태 - 로그인 페이지로 리다이렉트
            logger.warn("미로그인 상태로 /board 접근 시도");
            response.sendRedirect(request.getContextPath() + "/member/login");
            return;
        }

        // 로그인 상태 확인 - 바둑 페이지로 포워딩
        MemberVO loginMember = (MemberVO) session.getAttribute("loginMember");
        logger.info("사용자 {} 가 바둑 페이지 접근", loginMember.getLoginId());
        request.getRequestDispatcher("/WEB-INF/views/board/board.jsp").forward(request, response);
    }
}
