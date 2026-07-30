package com.dida.filter;

import com.dida.utils.UserContext;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@WebFilter("/*")
public class LogFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        //获取http请求
        HttpServletRequest req = (HttpServletRequest) request;
        // 从请求属性中获取用户名（由 AccessFilter 设置）
        String userName = (String) req.getAttribute("userName");
        if (userName != null) {
            UserContext.setCurrentUser(userName);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}