package com.omok.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 문자 인코딩 필터
 * 모든 요청과 응답에 대해 UTF-8 인코딩을 설정합니다.
 */
@WebFilter("/*")
public class CharacterEncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // web.xml에서 encoding 파라미터를 읽어옴 (설정되어 있으면)
        String encodingParam = filterConfig.getInitParameter("encoding");
        if (encodingParam != null && !encodingParam.isEmpty()) {
            this.encoding = encodingParam;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 요청 인코딩 설정
        request.setCharacterEncoding(encoding);

        // 응답 인코딩 설정
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html; charset=" + encoding);

        // 다음 필터 또는 서블릿으로 요청 전달
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 리소스 정리 (필요시)
    }
}
