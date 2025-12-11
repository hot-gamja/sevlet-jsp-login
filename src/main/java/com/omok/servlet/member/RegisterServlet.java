package com.omok.servlet.member;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.omok.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 회원가입 처리 서블릿
 */
@WebServlet(urlPatterns = {"/member/register", "/member/join"})
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RegisterServlet.class);
    private final MemberService memberService = new MemberService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 회원가입 페이지로 포워딩
        request.getRequestDispatcher("/WEB-INF/views/member/register.jsp").forward(request, response);
    }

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

            String username = jsonRequest.has("username") ? jsonRequest.get("username").getAsString().trim() : "";
            String password = jsonRequest.has("password") ? jsonRequest.get("password").getAsString().trim() : "";
            String name = jsonRequest.has("name") ? jsonRequest.get("name").getAsString().trim() : "";
            String email = jsonRequest.has("email") ? jsonRequest.get("email").getAsString().trim() : "";

            // 회원가입 처리 (Service 레이어에서 검증 수행)
            boolean result = memberService.register(username, password, name, email.isEmpty() ? null : email);

            if (result) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "회원가입이 완료되었습니다.");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "회원가입 중 오류가 발생했습니다. 다시 시도해주세요.");
            }

        } catch (IllegalArgumentException e) {
            // 입력값 검증 실패 또는 중복 오류
            logger.warn("회원가입 실패: {}", e.getMessage());
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", e.getMessage());
        } catch (Exception e) {
            logger.error("회원가입 처리 중 오류 발생", e);
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "서버 오류가 발생했습니다.");
        } finally {
            out.print(gson.toJson(jsonResponse));
            out.flush();
        }
    }
}
