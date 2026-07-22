package com.dida.servlet;

import com.dida.pojo.Asset;
import com.dida.pojo.PageBean;
import com.dida.pojo.Category;
import com.dida.pojo.Supplier;
import com.dida.service.AssetService;
import com.dida.service.CategoryService;
import com.dida.service.SupplierService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

@WebServlet("/asset/*")
public class AssetServlet extends BaseServlet {

    private AssetService assetService = new AssetService();
    private CategoryService categoryService = new CategoryService();
    private SupplierService supplierService = new SupplierService();

    public String list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int page = 1, pageSize = 5;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) {}
        try { pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (NumberFormatException ignored) {}

        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";

        PageBean<Asset> pageBean = assetService.findByPage(page, pageSize, keyword);

        req.setAttribute("pageBean", pageBean);
        req.setAttribute("assetList", pageBean.getList());
        req.setAttribute("currentPage", pageBean.getPageNum());
        req.setAttribute("totalPage", pageBean.getTotalPage());
        req.setAttribute("totalCount", pageBean.getTotalCount());
        req.setAttribute("keyword", keyword);

        return "asset_list.jsp";
    }

    public String edit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        Asset asset = null;

        if (idStr != null && !idStr.isEmpty()) {
            asset = assetService.findById(Integer.parseInt(idStr));
        }

        if (asset == null) {
            asset = new Asset();
            String maxCode = assetService.findMaxCode();
            String newCode = generateNextCode(maxCode);
            asset.setCode(newCode);
            asset.setCurrentQuantity(0);
            asset.setSafetyQuantity(5);
            asset.setWarrantyMonths(12);
            asset.setStatus(1);
        }

        req.setAttribute("asset", asset);

        List<Category> categoryList = categoryService.findAll();
        List<Supplier> supplierList = supplierService.findByKeyword("");
        req.setAttribute("categoryList", categoryList);
        req.setAttribute("supplierList", supplierList);

        return "asset_form.jsp";
    }

    private String generateNextCode(String maxCode) {
        if (maxCode == null || maxCode.isEmpty()) {
            return "ZC-2026-0001";
        }
        String[] parts = maxCode.split("-");
        if (parts.length != 3) {
            return "ZC-2026-0001";
        }
        try {
            int num = Integer.parseInt(parts[2]);
            num++;
            return String.format("ZC-2026-%04d", num);
        } catch (NumberFormatException e) {
            return "ZC-2026-0001";
        }
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            // 调用 Service 逻辑删除（改为状态 4）
            assetService.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:asset/list";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String code = req.getParameter("code");
        String name = req.getParameter("name");
        String categoryIdStr = req.getParameter("categoryId");
        String supplierIdStr = req.getParameter("supplierId");
        String currentQuantityStr = req.getParameter("currentQuantity");
        String safetyQuantityStr = req.getParameter("safetyQuantity");
        String purchaseDateStr = req.getParameter("purchaseDate");
        String warrantyMonthsStr = req.getParameter("warrantyMonths");
        String statusStr = req.getParameter("status");

        if (code == null || code.trim().isEmpty()) {
            req.setAttribute("errorMsg", "资产编码不能为空");
            return edit(req, resp);
        }
        if (name == null || name.trim().isEmpty()) {
            req.setAttribute("errorMsg", "资产名称不能为空");
            return edit(req, resp);
        }
        if (categoryIdStr == null || categoryIdStr.isEmpty()) {
            req.setAttribute("errorMsg", "请选择分类");
            return edit(req, resp);
        }

        Asset asset = new Asset();
        if (idStr != null && !idStr.isEmpty()) {
            asset.setId(Integer.parseInt(idStr));
        }
        asset.setCode(code);
        asset.setName(name);
        asset.setCategoryId(Integer.parseInt(categoryIdStr));
        if (supplierIdStr != null && !supplierIdStr.isEmpty()) {
            asset.setSupplierId(Integer.parseInt(supplierIdStr));
        }
        asset.setCurrentQuantity(currentQuantityStr != null && !currentQuantityStr.isEmpty() ? Integer.parseInt(currentQuantityStr) : 0);
        asset.setSafetyQuantity(safetyQuantityStr != null && !safetyQuantityStr.isEmpty() ? Integer.parseInt(safetyQuantityStr) : 5);

        if (purchaseDateStr != null && !purchaseDateStr.isEmpty()) {
            try {
                Date purchaseDate = new SimpleDateFormat("yyyy-MM-dd").parse(purchaseDateStr);
                asset.setPurchaseDate(purchaseDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        asset.setWarrantyMonths(warrantyMonthsStr != null && !warrantyMonthsStr.isEmpty() ? Integer.parseInt(warrantyMonthsStr) : 12);
        asset.setStatus(statusStr != null && !statusStr.isEmpty() ? Integer.parseInt(statusStr) : 1);

        try {
            assetService.save(asset);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("errorMsg", "保存失败：" + e.getMessage());
            req.setAttribute("asset", asset);
            req.setAttribute("categoryList", categoryService.findAll());
            req.setAttribute("supplierList", supplierService.findByKeyword(""));
            return "asset_form.jsp";
        }

        return "redirect:asset/list";
    }
}