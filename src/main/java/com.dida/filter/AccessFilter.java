package com.dida.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebFilter("/*")
public class AccessFilter implements Filter {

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
    // 注意：更复杂的匹配可用正则，此处简化
    private static final List<UrlPermMapping> URL_PERM_MAPPINGS = Arrays.asList(
            new UrlPermMapping("/dashboard", "dashboard:view"),
            new UrlPermMapping("/asset/list", "asset:list"),
            new UrlPermMapping("/asset/edit", "asset:add", "asset:edit"),   // 新增或编辑都需要 add 或 edit
            new UrlPermMapping("/asset/save", "asset:add", "asset:edit"),
            new UrlPermMapping("/asset/delete", "asset:delete"),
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

    // 特殊处理：领用归还中的“归还”操作通过参数 method=return
    private static final String REQUISITION_RETURN_PERM = "requisition:return";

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

        // 2. 判断是否已登录（从 Session 检查 userId）
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        // 3. 获取当前用户权限集合
        Set<String> userPerms = (Set<String>) session.getAttribute("permissions");
        if (userPerms == null) {
            userPerms = new HashSet<>();
        }

        // 4. 检查当前请求所需的权限
        String requiredPerm = null;
        // 特殊：处理 /requisition/list?method=return
        if (path.equals("/requisition/list") && "return".equals(req.getParameter("method"))) {
            requiredPerm = REQUISITION_RETURN_PERM;
        } else {
            // 遍历映射，找到匹配的权限（路径前缀匹配）
            for (UrlPermMapping mapping : URL_PERM_MAPPINGS) {
                if (path.startsWith(mapping.url)) {
                    // 如果该路径需要多个权限（任一即可）
                    for (String perm : mapping.perms) {
                        if (userPerms.contains(perm)) {
                            requiredPerm = null; // 拥有权限，无需拦截
                            break;
                        }
                    }
                    if (requiredPerm == null) {
                        // 若没有匹配到任何权限，但映射定义了权限，则说明缺少权限
                        if (mapping.perms.length > 0) {
                            requiredPerm = mapping.perms[0]; // 取第一个作为示例
                        }
                    }
                    break;
                }
            }
        }

        // 如果 requiredPerm 不为空，说明未匹配到权限，拒绝访问
        if (requiredPerm != null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "您没有访问该页面的权限");
            return;
        }

        // 5. 权限通过，继续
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