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
 * 로그인 체크 필터
 * 로그인이 필요한 페이지 접근 시 인증 여부를 확인합니다.
 */
@WebFilter("/*")
public class LoginCheckFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(LoginCheckFilter.class);

    // 로그인 없이 접근 가능한 화이트리스트 URL
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/",
            "/member/login",
            "/member/register",
            "/member/join",
            "/member/logout",
            "/index.jsp",
            "/index.html"
    );

    // 정적 리소스 경로 (접두사 매칭)
    private static final List<String> STATIC_RESOURCES = Arrays.asList(
            "/css/",
            "/js/",
            "/images/",
            "/static/",
            "/resources/",
            "/WEB-INF/"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LoginCheckFilter 초기화");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        logger.debug("요청 경로: {}", path);

        // 화이트리스트 URL 체크
        if (isWhiteListUrl(path)) {
            logger.debug("화이트리스트 URL, 필터 통과: {}", path);
            chain.doFilter(request, response);
            return;
        }

        // 정적 리소스 체크
        if (isStaticResource(path)) {
            logger.debug("정적 리소스, 필터 통과: {}", path);
            chain.doFilter(request, response);
            return;
        }

        // 세션에서 로그인 정보 확인
        HttpSession session = httpRequest.getSession(false);

        if (session != null && session.getAttribute("loginMember") != null) {
            // 로그인 상태 - 요청 계속 진행
            logger.debug("로그인 확인됨, 요청 진행: {}", path);
            chain.doFilter(request, response);
        } else {
            // 미로그인 상태 - 로그인 페이지로 리다이렉트
            logger.warn("미인증 접근 시도: {}", path);
            httpResponse.sendRedirect(contextPath + "/member/login");
        }
    }

    @Override
    public void destroy() {
        logger.info("LoginCheckFilter 종료");
    }

    /**
     * 화이트리스트 URL 여부 확인 (정확한 매칭)
     */
    private boolean isWhiteListUrl(String path) {
        return WHITE_LIST.contains(path);
    }

    /**
     * 정적 리소스 URL 여부 확인 (접두사 매칭)
     */
    private boolean isStaticResource(String path) {
        return STATIC_RESOURCES.stream().anyMatch(path::startsWith);
    }
}
