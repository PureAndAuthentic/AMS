package com.dida.servlet;

import com.dida.pojo.Asset;
import com.dida.pojo.RequisitionRegistration;
import com.dida.pojo.MaintenanceOrder;
import com.dida.service.AssetService;
import com.dida.service.RequisitionService;
import com.dida.service.MaintenanceService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private AssetService assetService = new AssetService();
    private RequisitionService requisitionService = new RequisitionService();
    private MaintenanceService maintenanceService = new MaintenanceService();

    public String list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 统计卡片
        int totalAssets = assetService.countTotalAssets();
        int stockWarningCount = assetService.countStockWarning();
        int pendingCount = requisitionService.countPending();
        int ongoingCount = maintenanceService.countOngoing();

        // 预警列表（仅前5条）
        List<Asset> stockWarningList = assetService.findStockWarningAssets();
        List<Asset> expiryWarningList = assetService.findExpiryWarningAssets();
        if (stockWarningList.size() > 5) stockWarningList = stockWarningList.subList(0, 5);
        if (expiryWarningList.size() > 5) expiryWarningList = expiryWarningList.subList(0, 5);

        // 最近记录
        List<RequisitionRegistration> recentRequisitions = requisitionService.findRecentList(5);
        List<MaintenanceOrder> recentMaintenances = maintenanceService.findRecentList(5);

        // 保存到 request
        req.setAttribute("totalAssets", totalAssets);
        req.setAttribute("stockWarningCount", stockWarningCount);
        req.setAttribute("pendingCount", pendingCount);
        req.setAttribute("ongoingCount", ongoingCount);

        req.setAttribute("stockWarningList", stockWarningList);
        req.setAttribute("expiryWarningList", expiryWarningList);

        req.setAttribute("recentRequisitions", recentRequisitions);
        req.setAttribute("recentMaintenances", recentMaintenances);

        return "dashboard.jsp";
    }
}