package com.omok.servlet.member;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 로그인 처리 서블릿
 */
@WebServlet("/member/login")
public class LoginServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);
    private final MemberService memberService = new MemberService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // JSON 응답 설정
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Gson gson = new Gson();
        JsonObject jsonResponse = new JsonObject();
        PrintWriter out = response.getWriter();

        try {
            // JSON 요청 파싱
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JsonObject jsonRequest = gson.fromJson(sb.toString(), JsonObject.class);

            String loginId = jsonRequest.has("loginId") ? jsonRequest.get("loginId").getAsString().trim() : "";
            String password = jsonRequest.has("password") ? jsonRequest.get("password").getAsString().trim() : "";

            // 로그인 처리
            MemberVO member = memberService.login(loginId, password);

            // 로그인 성공 - 세션에 사용자 정보 저장
            HttpSession session = request.getSession();
            session.setAttribute("loginMember", member);

            logger.info("로그인 성공: {}", loginId);

            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("message", "로그인되었습니다.");

        } catch (IllegalArgumentException e) {
            // 입력값 검증 실패
            logger.warn("로그인 실패: {}", e.getMessage());
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", e.getMessage());
        } catch (Exception e) {
            // 기타 오류
            logger.error("로그인 처리 중 오류 발생", e);
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "로그인 처리 중 오류가 발생했습니다.");
        } finally {
            out.print(gson.toJson(jsonResponse));
            out.flush();
        }
    }
}
