package com.dida.servlet;

import com.dida.pojo.Asset;
import com.dida.pojo.PageBean;
import com.dida.pojo.Category;
import com.dida.pojo.Supplier;
import com.dida.pojo.OperationLog;
import com.dida.service.AssetService;
import com.dida.service.CategoryService;
import com.dida.service.SupplierService;
import com.dida.service.OperationLogService;
import com.dida.utils.ExcelExportUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/asset/*")
public class AssetServlet extends BaseServlet {

    private AssetService assetService = new AssetService();
    private CategoryService categoryService = new CategoryService();
    private SupplierService supplierService = new SupplierService();
    private OperationLogService logService = new OperationLogService();
    private ObjectMapper objectMapper = new ObjectMapper();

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

        req.setAttribute("assetOptions", assetService.findAllOptions());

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

    // ================== 新增接口：添加单个扩展属性 ==================
    public void addExtra(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String assetIdStr = req.getParameter("assetId");
        String key = req.getParameter("key");
        String value = req.getParameter("value");

        Map<String, Object> result = new HashMap<>();
        if (assetIdStr == null || assetIdStr.isEmpty() || key == null || key.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "资产ID和属性名不能为空");
            out.write(objectMapper.writeValueAsString(result));
            return;
        }

        try {
            Integer assetId = Integer.parseInt(assetIdStr);
            assetService.addExtra(assetId, key.trim(), value != null ? value.trim() : "");
            result.put("code", 200);
            result.put("msg", "属性添加成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "添加失败：" + e.getMessage());
        }
        out.write(objectMapper.writeValueAsString(result));
    }

    // ================== 新增接口：获取资产详情（含 extra） ==================
    public void detail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.write("{}");
            return;
        }
        Asset asset = assetService.findById(Integer.parseInt(idStr));
        if (asset == null) {
            out.write("{}");
            return;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("id", asset.getId());
        map.put("name", asset.getName());
        map.put("extra", asset.getExtra());
        out.write(objectMapper.writeValueAsString(map));
    }

    // ================== 新增接口：获取资产变更历史 ==================
    public void history(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.write("[]");
            return;
        }
        Integer assetId = Integer.parseInt(idStr);
        List<OperationLog> logs = logService.getHistory("asset", assetId);
        // 将日志列表转为 JSON
        out.write(objectMapper.writeValueAsString(logs));
    }


    // 在 AssetServlet 的 export 方法中

    public void export(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            // 获取全部资产数据
            List<Asset> assetList = assetService.findByPage(1, Integer.MAX_VALUE, "").getList();

            // 指定要导出的字段及表头（增加 createTime 和 extra）
            String[] fieldNames = {
                    "id", "code", "name", "categoryName", "supplierName",
                    "currentQuantity", "safetyQuantity", "purchaseDate", "warrantyMonths",
                    "status", "createTime", "extra"
            };
            String[] headers = {
                    "ID", "编码", "名称", "分类", "供应商",
                    "库存", "安全库存", "购入日期", "质保月数",
                    "状态", "创建时间", "扩展属性"
            };

            // 调用工具类导出
            ExcelExportUtil.exportExcel(resp, "资产列表", assetList, Asset.class, fieldNames, headers);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "导出失败：" + e.getMessage());
        }
    }
}