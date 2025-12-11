package com.omok.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 인증 필터
 * 로그인이 필요한 페이지 접근 시 인증 여부를 확인합니다.
 */
@WebFilter("/game/*")
public class AuthenticationFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    // 인증 없이 접근 가능한 URL 목록
    private static final List<String> EXCLUDE_URLS = Arrays.asList(
            "/member/login",
            "/member/register",
            "/member/logout",
            "/css/",
            "/js/",
            "/images/"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthenticationFilter 초기화");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // 제외 URL 확인
        if (isExcludeUrl(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 세션에서 로그인 정보 확인
        HttpSession session = httpRequest.getSession(false);

        if (session != null && session.getAttribute("loginMember") != null) {
            // 로그인 상태 - 요청 계속 진행
            chain.doFilter(request, response);
        } else {
            // 미로그인 상태 - 로그인 페이지로 리다이렉트
            logger.warn("미인증 접근 시도: {}", path);
            httpResponse.sendRedirect(contextPath + "/member/login");
        }
    }

    @Override
    public void destroy() {
        logger.info("AuthenticationFilter 종료");
    }

    /**
     * 제외 URL 여부 확인
     */
    private boolean isExcludeUrl(String path) {
        return EXCLUDE_URLS.stream().anyMatch(path::startsWith);
    }
}
