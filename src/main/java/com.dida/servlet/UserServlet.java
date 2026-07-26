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

        //根据前端请求获取地址
        //根据请求获取项目路径
        //地址-项目路径=请求方法
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());


        //对于/login方法，转发login.jsp界面
        if ("/login".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        //相对地址以/api/user/开头
        if (path.startsWith("/api/user/")) {
            resp.setContentType("application/json;charset=UTF-8");
            //方法名 = 相对地址 - /api/user/
            String pathInfo = path.substring("/api/user/".length());
            //方法名为login
            if ("login".equals(pathInfo)) {
                //执行登录
                doLogin(req, resp);
                //方法名为logout
            } else if ("logout".equals(pathInfo)) {
                //执行登出
                doLogout(req, resp);
            } else {
                //兜底处理前端的错误访问
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到操作");
            }
            return;
        }
        //防御性编程，兜底接住未结束的程序
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void doLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        //获取用户名、密码
        String userName = req.getParameter("userName");
        String password = req.getParameter("password");
        //定义result用来向响应体写入数据
        Map<String, Object> result = new HashMap<>();

        //用户名和密码为空时
        if (userName == null || password == null) {
            //写入响应码
            //写入响应信息
            result.put("code", 400);
            result.put("msg", "用户名和密码不能为空");
            //写入响应体中
            writeJson(resp, result);
            return;
        }
        //获取用户实例
        User user = userService.findByUserName(userName);
        //用户不存在
        if (user == null) {
            //写入响应码
            //写入响应消息
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
            //写入响应体
            writeJson(resp, result);
            //登陆结束
            return;
        }
        //获取密码加密后的密文
        String encryptedPassword = md5(password);
        //密码不一致
        if (!user.getPassword().equals(encryptedPassword)) {
            //返回响应码
            //返回响应消息
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
            //写入响应体
            writeJson(resp, result);
            return;
        }

        // 获取用户权限列表
        List<String> permissions = userService.getUserPermissions(user.getUserName());
        // 若用户无角色，默认给一个空权限集合，确保不会因为null出错
        if (permissions == null) permissions = java.util.Collections.emptyList();

        // 生成 JWT
        String token = JwtUtil.generateToken(userName, user.getId(), user.getRoleId(), permissions);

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