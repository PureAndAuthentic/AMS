package com.dida.servlet;

import com.dida.pojo.User;
import com.dida.service.UserService;
import com.dida.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet({"/api/user/*", "/login"})
public class UserServlet extends HttpServlet {

    private UserService userService = new UserService();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        if ("/login".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        if (path.startsWith("/api/user/")) {
            resp.setContentType("application/json;charset=UTF-8");
            String pathInfo = path.substring("/api/user/".length());
            if ("login".equals(pathInfo)) {
                doLogin(req, resp);
            } else if ("logout".equals(pathInfo)) {
                doLogout(req, resp);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到操作");
            }
            return;
        }

        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void doLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String userName = req.getParameter("userName");
        String password = req.getParameter("password");

        Map<String, Object> result = new HashMap<>();
        if (userName == null || password == null) {
            result.put("code", 400);
            result.put("msg", "用户名和密码不能为空");
            writeJson(resp, result);
            return;
        }

        User user = userService.findByUserName(userName);
        if (user == null) {
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
            writeJson(resp, result);
            return;
        }

        String encryptedPassword = md5(password);
        if (!user.getPassword().equals(encryptedPassword)) {
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
            writeJson(resp, result);
            return;
        }

        // 获取用户权限列表
        List<String> permissions = userService.getUserPermissions(user.getId());
        // 若用户无角色，默认给一个空权限集合，确保不会因为null出错
        if (permissions == null) permissions = java.util.Collections.emptyList();

        // 将权限存入 Session
        HttpSession session = req.getSession();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getUserName());
        session.setAttribute("roleId", user.getRoleId());
        session.setAttribute("roleName", user.getRoleName());
        session.setAttribute("permissions", permissions);

        // 生成 JWT（使用 roleId 作为 access，或自定义）
        String token = JwtUtil.generateToken(userName, user.getId(), user.getRoleId());

        Cookie cookie = new Cookie("token", token);
        cookie.setPath("/");
        cookie.setMaxAge(3600);
        cookie.setHttpOnly(false);
        resp.addCookie(cookie);

        result.put("code", 200);
        result.put("msg", "登录成功");
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userName", userName);
        data.put("roleId", user.getRoleId());
        data.put("roleName", user.getRoleName());
        result.put("data", data);
        writeJson(resp, result);
    }

    private void doLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 清除 Session
        req.getSession().invalidate();

        Cookie cookie = new Cookie("token", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        resp.addCookie(cookie);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "已退出");
        writeJson(resp, result);
    }

    private void writeJson(HttpServletResponse resp, Object data) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print(objectMapper.writeValueAsString(data));
        out.flush();
    }

    private String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
}