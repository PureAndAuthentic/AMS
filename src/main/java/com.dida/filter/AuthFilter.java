package com.dida.filter;

import com.dida.utils.JwtUtil;
import io.jsonwebtoken.Claims;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthFilter implements Filter {

    // 白名单（无需登录，也无需权限）
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/login",
            "/api/user/login",
            "/api/user/logout",
            "/css/",
            "/js/",
            "/images/",
            "/webjars/"
    );

    // URL 与所需权限的映射（部分路径采用前缀匹配）
    private static final List<UrlPermMapping> URL_PERM_MAPPINGS = Arrays.asList(
            new UrlPermMapping("/dashboard", "dashboard:view"),
            new UrlPermMapping("/asset/list", "asset:list"),
            new UrlPermMapping("/asset/edit", "asset:add", "asset:edit"),
            new UrlPermMapping("/asset/save", "asset:add", "asset:edit"),
            new UrlPermMapping("/asset/delete", "asset:delete"),
            new UrlPermMapping("/asset/addExtra", "asset:addExtra"),
            new UrlPermMapping("/asset/detail", "asset:list"),
            new UrlPermMapping("/supplier/list", "supplier:list"),
            new UrlPermMapping("/supplier/save", "supplier:add"),
            new UrlPermMapping("/supplier/delete", "supplier:delete"),
            new UrlPermMapping("/category/list", "category:list"),
            new UrlPermMapping("/category/save", "category:add"),
            new UrlPermMapping("/category/delete", "category:delete"),
            new UrlPermMapping("/requisition/list", "requisition:list"),
            new UrlPermMapping("/requisition/edit", "requisition:add", "requisition:edit"),
            new UrlPermMapping("/requisition/save", "requisition:add", "requisition:edit"),
            new UrlPermMapping("/requisition/delete", "requisition:delete"),
            new UrlPermMapping("/requisition/detail", "requisition:list"),
            new UrlPermMapping("/maintenance/list", "maintenance:list"),
            new UrlPermMapping("/maintenance/edit", "maintenance:add", "maintenance:edit"),
            new UrlPermMapping("/maintenance/save", "maintenance:add", "maintenance:edit"),
            new UrlPermMapping("/maintenance/delete", "maintenance:delete"),
            new UrlPermMapping("/maintenance/detail", "maintenance:list"),
            new UrlPermMapping("/stock-warning", "stock:view"),
            new UrlPermMapping("/expiry-warning", "expiry:view")
    );

    private static final String REQUISITION_RETURN_PERM = "requisition:requisitionReturn";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        // 1. 白名单直接放行
        for (String white : WHITE_LIST) {
            if (path.startsWith(white)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 2. 判断是否已登录
        Cookie[] cookies = req.getCookies();
        String token = null;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                }
            }
        }
        if (token == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<String> userPerms = null;
        try {
            Claims claims = JwtUtil.parseToken(token);
            userPerms = (List<String>) claims.get("permissions");
            req.setAttribute("permissions", userPerms);
            req.setAttribute("userName", claims.getSubject());
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 4. 检查当前请求所需的权限
        String requiredPerm = null;
        if (path.equals("/requisition/list") && "requisitionReturn".equals(req.getParameter("method"))) {
            requiredPerm = null;
        } else {
            for (UrlPermMapping mapping : URL_PERM_MAPPINGS) {
                if (path.startsWith(mapping.url)) {
                    boolean hasPerm = false;
                    for (String perm : mapping.perms) {
                        if (userPerms.contains(perm)) {
                            hasPerm = true;
                            break;
                        }
                    }
                    if (!hasPerm) {
                        requiredPerm = "required";
                    }
                    break;
                }
            }
        }

        // 5. 权限不足 → 转发到自定义 403 错误页面
        if (requiredPerm != null) {
            // 设置错误信息并转发
            req.setAttribute("errorMsg", "您没有访问该页面的权限（403）");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
            return;
        }

        // 6. 权限通过，继续
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}

    // 内部类：URL-权限映射
    private static class UrlPermMapping {
        String url;
        String[] perms;
        UrlPermMapping(String url, String... perms) {
            this.url = url;
            this.perms = perms;
        }
    }
}