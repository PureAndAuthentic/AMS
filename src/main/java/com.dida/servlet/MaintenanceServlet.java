package com.dida.servlet;

import com.dida.pojo.MaintenanceOrder;
import com.dida.pojo.MaintenanceOrderDetails;
import com.dida.pojo.PageBean;
import com.dida.service.MaintenanceService;
import com.dida.service.AssetService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/maintenance/*")
public class MaintenanceServlet extends BaseServlet {

    private MaintenanceService service = new MaintenanceService();
    private AssetService assetService = new AssetService();

    public String list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int page = 1, pageSize = 5;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) {}
        try { pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (NumberFormatException ignored) {}
        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";
        PageBean<MaintenanceOrder> pageBean = service.findByPage(page, pageSize, keyword);
        req.setAttribute("pageBean", pageBean);
        req.setAttribute("list", pageBean.getList());
        req.setAttribute("currentPage", pageBean.getPageNum());
        req.setAttribute("totalPage", pageBean.getTotalPage());
        req.setAttribute("totalCount", pageBean.getTotalCount());
        req.setAttribute("keyword", keyword);
        return "maintenance_order_list.jsp";
    }

    public String edit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        MaintenanceOrder master = null;
        List<MaintenanceOrderDetails> details = new ArrayList<>();
        if (idStr != null && !idStr.isEmpty()) {
            int id = Integer.parseInt(idStr);
            master = service.findById(id);
            details = service.findDetailsByMasterId(id);
        }
        if (master == null) {
            master = new MaintenanceOrder();
            master.setMaintenanceOrderNo(service.generateMaintenanceOrderNo());
            master.setStatus(1);
        }
        req.setAttribute("master", master);
        req.setAttribute("details", details);
        req.setAttribute("assetList", assetService.findByPage(1, 999, "").getList());
        return "maintenance_order_form.jsp";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            service.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:maintenance/list";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String maintenanceOrderNo = req.getParameter("maintenanceOrderNo");
        String repairTechnician = req.getParameter("repairTechnician");
        String phone = req.getParameter("phone");
        String statusStr = req.getParameter("status");
        String remark = req.getParameter("remark");

        MaintenanceOrder master = new MaintenanceOrder();
        if (idStr != null && !idStr.isEmpty()) master.setId(Integer.parseInt(idStr));
        master.setMaintenanceOrderNo(maintenanceOrderNo);
        master.setRepairTechnician(repairTechnician);
        master.setPhone(phone);
        master.setStatus(statusStr != null ? Integer.parseInt(statusStr) : 1);
        master.setRemark(remark);

        // 解析明细
        String[] assetIds = req.getParameterValues("assetId");
        String[] repairContents = req.getParameterValues("repairContent");
        String[] quantities = req.getParameterValues("quantity");
        String[] units = req.getParameterValues("unit");
        String[] durations = req.getParameterValues("repairDuration");
        String[] costs = req.getParameterValues("cost");

        List<MaintenanceOrderDetails> details = new ArrayList<>();
        if (assetIds != null) {
            for (int i = 0; i < assetIds.length; i++) {
                if (assetIds[i] != null && !assetIds[i].isEmpty()) {
                    MaintenanceOrderDetails d = new MaintenanceOrderDetails();
                    d.setAssetId(Integer.parseInt(assetIds[i]));
                    d.setRepairContent(repairContents[i]);
                    d.setQuantity(Integer.parseInt(quantities[i]));
                    d.setUnit(units[i]);
                    d.setRepairDuration(new BigDecimal(durations[i]));
                    d.setCost(new BigDecimal(costs[i]));
                    details.add(d);
                }
            }
        }

        try {
            service.saveMasterWithDetails(master, details);
        } catch (Exception e) {
            req.setAttribute("errorMsg", "保存失败：" + e.getMessage());
            req.setAttribute("master", master);
            req.setAttribute("details", details);
            req.setAttribute("assetList", assetService.findByPage(1, 999, "").getList());
            return "maintenance_order_form.jsp";
        }
        return "redirect:maintenance/list";
    }

    public String detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) return "redirect:maintenance/list";
        int id = Integer.parseInt(idStr);
        MaintenanceOrder master = service.findById(id);
        List<MaintenanceOrderDetails> details = service.findDetailsByMasterId(id);
        req.setAttribute("master", master);
        req.setAttribute("details", details);
        return "maintenance_order_details.jsp";
    }
}