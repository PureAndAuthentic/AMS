package com.dida.filter;

import com.dida.utils.JwtUtil;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class UserFilter implements Filter {

    // 白名单（无需登录即可访问）
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/login",              // 登录页面
            "/api/user/login",     // 登录接口
            "/api/user/logout",    // 登出接口
            "/api/chart-data",     // 图表数据接口
            "/css/",
            "/js/",
            "/images/",
            "/webjars/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        // 判断是否在白名单中
        for (String white : WHITE_LIST) {
            if (path.startsWith(white)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 尝试从 Cookie 中获取 token
        String token = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        // 如果 Cookie 中没有，再从 Header 中获取
        if (token == null) {
            String authHeader = req.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }
        }

        // 验证 token
        if (token == null || !JwtUtil.validateToken(token)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Token 有效，将用户信息放入请求属性
        Integer userId = JwtUtil.getUserId(token);
        String userName = JwtUtil.getUsername(token);
        Integer access = JwtUtil.getAccess(token);
        req.setAttribute("userId", userId);
        req.setAttribute("userName", userName);
        req.setAttribute("access", access);

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}