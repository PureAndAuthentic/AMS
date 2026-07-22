package com.dida.servlet;

import com.dida.pojo.PageBean;
import com.dida.pojo.Supplier;
import com.dida.service.SupplierService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/supplier/*")
public class SupplierServlet extends BaseServlet {

    private SupplierService supplierService = new SupplierService();

    public String list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int page = 1, pageSize = 5;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) {}
        try { pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (NumberFormatException ignored) {}

        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";

        PageBean<Supplier> pageBean = supplierService.findByPage(page, pageSize, keyword);

        req.setAttribute("pageBean", pageBean);
        req.setAttribute("supplierList", pageBean.getList());
        req.setAttribute("currentPage", pageBean.getPageNum());
        req.setAttribute("totalPage", pageBean.getTotalPage());
        req.setAttribute("totalCount", pageBean.getTotalCount());
        req.setAttribute("keyword", keyword);

        return "supplier_list.jsp";
    }

    public String edit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            Supplier supplier = supplierService.findById(Integer.parseInt(idStr));
            req.setAttribute("supplier", supplier);
        }
        return "supplier_form.jsp";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            supplierService.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:supplier/list";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String name = req.getParameter("name");
        String contact = req.getParameter("contact");
        String phone = req.getParameter("phone");
        String address = req.getParameter("address");

        if (name == null || name.trim().isEmpty()) {
            req.setAttribute("errorMsg", "供应商名称不能为空");
            return "supplier_form.jsp";
        }

        Supplier supplier = new Supplier();
        if (idStr != null && !idStr.isEmpty()) {
            int id = Integer.parseInt(idStr);
            Supplier existing = supplierService.findById(id);
            if (existing != null) {
                supplier.setStatus(existing.getStatus());
                supplier.setId(id);
            } else {
                supplier.setStatus(1);
            }
        } else {
            supplier.setStatus(1);
        }

        supplier.setName(name);
        supplier.setContact(contact);
        supplier.setPhone(phone);
        supplier.setAddress(address);

        supplierService.save(supplier);
        return "redirect:supplier/list";
    }
}