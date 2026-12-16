package com.dida.servlet;

import com.dida.pojo.Asset;
import com.dida.pojo.Category;
import com.dida.pojo.Supplier;
import com.dida.pojo.PageBean;
import com.dida.pojo.OperationLog;
import com.dida.service.AssetService;
import com.dida.service.CategoryService;
import com.dida.service.SupplierService;
import com.dida.service.OperationLogService;
import com.dida.utils.ExcelExportUtil;
import com.dida.utils.ExcelImportUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;

@WebServlet("/asset/*")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 1,   // 1 MB
        maxFileSize = 1024 * 1024 * 10,        // 10 MB
        maxRequestSize = 1024 * 1024 * 15      // 15 MB
)
public class AssetServlet extends BaseServlet {

    private AssetService assetService = new AssetService();
    private CategoryService categoryService = new CategoryService();
    private SupplierService supplierService = new SupplierService();
    private OperationLogService logService = new OperationLogService();
    private ObjectMapper objectMapper = new ObjectMapper();

    // ------------------------- 原有 list 方法 -------------------------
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

    // ------------------------- 原有 edit 方法 -------------------------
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

    // ------------------------- 原有 delete 方法 -------------------------
    public String delete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            assetService.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:asset/list";
    }

    // ------------------------- 原有 save 方法 -------------------------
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

    // ------------------------- 原有 addExtra 方法 -------------------------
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

    // ------------------------- 原有 detail 方法 -------------------------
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

    // ------------------------- 原有 history 方法 -------------------------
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
        out.write(objectMapper.writeValueAsString(logs));
    }

    // ------------------------- 原有 export 方法 -------------------------
    public void export(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            // 获取全部资产数据
            List<Asset> assetList = assetService.findByPage(1, Integer.MAX_VALUE, "").getList();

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

            ExcelExportUtil.exportExcel(resp, "资产列表", assetList, Asset.class, fieldNames, headers);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "导出失败：" + e.getMessage());
        }
    }

    // ================== 新增：Excel 导入接口 ==================
    public void importExcel(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取上传的文件 Part
            Part filePart = req.getPart("file");
            if (filePart == null) {
                result.put("code", 400);
                result.put("msg", "未选择文件");
                out.write(objectMapper.writeValueAsString(result));
                return;
            }

            String fileName = filePart.getSubmittedFileName();
            if (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls")) {
                result.put("code", 400);
                result.put("msg", "仅支持 .xlsx 或 .xls 格式");
                out.write(objectMapper.writeValueAsString(result));
                return;
            }

            // 解析 Excel
            List<String> errors = new ArrayList<>();
            List<Asset> assetList = ExcelImportUtil.parseAssets(filePart.getInputStream(), errors);

            if (assetList.isEmpty() && errors.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "Excel 文件为空或没有有效数据");
                out.write(objectMapper.writeValueAsString(result));
                return;
            }

            // 获取系统中现有的分类和供应商（用于名称转ID）
            List<Category> allCategories = categoryService.findAll();
            List<Supplier> allSuppliers = supplierService.findByKeyword("");

            Map<String, Integer> categoryMap = new HashMap<>();
            for (Category c : allCategories) {
                categoryMap.put(c.getName(), c.getId());
            }
            Map<String, Integer> supplierMap = new HashMap<>();
            for (Supplier s : allSuppliers) {
                supplierMap.put(s.getName(), s.getId());
            }

            int successCount = 0;
            int failCount = 0;
            List<String> detailErrors = new ArrayList<>(errors);

            for (Asset asset : assetList) {
                // 根据分类名称查找ID
                String catName = asset.getCategoryName();
                if (catName != null && categoryMap.containsKey(catName)) {
                    asset.setCategoryId(categoryMap.get(catName));
                } else {
                    detailErrors.add("分类名称 '" + catName + "' 不存在，跳过导入");
                    failCount++;
                    continue;
                }

                // 根据供应商名称查找ID（可选）
                String supName = asset.getSupplierName();
                if (supName != null && !supName.isEmpty()) {
                    if (supplierMap.containsKey(supName)) {
                        asset.setSupplierId(supplierMap.get(supName));
                    } else {
                        // 供应商不存在，设为null，不强制
                        asset.setSupplierId(null);
                        detailErrors.add("供应商 '" + supName + "' 不存在，已忽略");
                    }
                }

                // 清除临时存放的名称（避免污染）
                asset.setCategoryName(null);
                asset.setSupplierName(null);

                // 保存资产
                try {
                    assetService.save(asset);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    detailErrors.add("保存资产 '" + asset.getName() + "' 失败：" + e.getMessage());
                }
            }

            result.put("code", 200);
            result.put("msg", "导入完成：成功 " + successCount + " 条，失败 " + failCount + " 条");
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            if (!detailErrors.isEmpty()) {
                result.put("errors", detailErrors);
            }
            out.write(objectMapper.writeValueAsString(result));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "导入异常：" + e.getMessage());
            out.write(objectMapper.writeValueAsString(result));
        }
    }
}