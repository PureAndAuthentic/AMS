package com.dida.servlet;

import com.dida.pojo.Category;
import com.dida.pojo.PageBean;
import com.dida.service.CategoryService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/category/*")
public class CategoryServlet extends BaseServlet {

    private CategoryService categoryService = new CategoryService();

    public String list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int page = 1, pageSize = 5;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) {}
        try { pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (NumberFormatException ignored) {}

        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";

        PageBean<Category> pageBean = categoryService.findByPage(page, pageSize, keyword);

        req.setAttribute("pageBean", pageBean);
        req.setAttribute("categoryList", pageBean.getList());
        req.setAttribute("currentPage", pageBean.getPageNum());
        req.setAttribute("totalPage", pageBean.getTotalPage());
        req.setAttribute("totalCount", pageBean.getTotalCount());
        req.setAttribute("keyword", keyword);

        return "category_list.jsp";
    }

    public String edit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            Category category = categoryService.findById(Integer.parseInt(idStr));
            req.setAttribute("category", category);
        }
        return "category_form.jsp";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            categoryService.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:category/list";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String name = req.getParameter("name");
        String description = req.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            req.setAttribute("errorMsg", "分类名称不能为空");
            return "category_form.jsp";
        }

        Category category = new Category();
        if (idStr != null && !idStr.isEmpty()) {
            category.setId(Integer.parseInt(idStr));
        }
        category.setName(name);
        category.setDescription(description);

        categoryService.save(category);
        return "redirect:category/list";
    }
}