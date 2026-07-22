package com.dida.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public abstract class BaseServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 设置编码
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        // ----- 核心改动：智能获取方法名 -----
        String methodName = req.getParameter("method");   // 优先使用 ?method=xxx

        if (methodName == null || methodName.trim().isEmpty()) {
            // 如果 method 参数不存在，尝试从路径中提取
            String pathInfo = req.getPathInfo();          // 如 /list, /edit, /delete, /save
            if (pathInfo != null && pathInfo.length() > 1) {
                // 去掉前导斜杠，得到方法名（如 "list"）
                methodName = pathInfo.substring(1);
            } else {
                // 若路径为 /supplier 或 /supplier/，默认执行 list
                methodName = "list";
            }
        }

        // 获取当前子类的 Class 对象
        Class<? extends BaseServlet> clazz = this.getClass();
        Method method;
        try {
            method = clazz.getMethod(methodName, HttpServletRequest.class, HttpServletResponse.class);
        } catch (NoSuchMethodException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "未找到对应操作：" + methodName);
            return;
        }

        try {
            Object result = method.invoke(this, req, resp);
            if (result != null) {
                String path = (String) result;
                if (path.startsWith("redirect:")) {
                    resp.sendRedirect(req.getContextPath() + "/" + path.substring(9));
                } else {
                    req.getRequestDispatcher("/WEB-INF/views/" + path).forward(req, resp);
                }
            }
        } catch (Exception e) {
            // 打印反射层包装异常
            e.printStackTrace();
            // 打印真正的业务异常（非常重要）
            if (e instanceof InvocationTargetException) {
                Throwable realCause = ((InvocationTargetException) e).getCause();
                realCause.printStackTrace();
                req.setAttribute("errorMsg", "系统错误：" + realCause.getMessage());
            } else {
                req.setAttribute("errorMsg", "系统错误：" + e.getMessage());
            }
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}