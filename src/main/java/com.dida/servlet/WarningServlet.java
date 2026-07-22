package com.dida.servlet;

import com.dida.pojo.Asset;
import com.dida.service.AssetService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet({"/stock-warning", "/expiry-warning"})
public class WarningServlet extends HttpServlet {

    private AssetService assetService = new AssetService();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        if (path.equals("/stock-warning")) {
            doStockWarning(req, resp);
        } else if (path.equals("/expiry-warning")) {
            doExpiryWarning(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    private void doStockWarning(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Asset> list = assetService.findStockWarningAssets();
        int count = assetService.countStockWarning();
        int suggestTotal = list.stream().mapToInt(a -> a.getSafetyQuantity() * 2 - a.getCurrentQuantity()).sum();

        req.setAttribute("stockWarningList", list);
        req.setAttribute("stockWarningCount", count);
        req.setAttribute("suggestTotal", suggestTotal);
        req.getRequestDispatcher("/WEB-INF/views/stock_warning.jsp").forward(req, resp);
    }

    private void doExpiryWarning(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Asset> list = assetService.findExpiryWarningAssets();
        // 手动计算到期日并设置到 request
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Asset a : list) {
            if (a.getPurchaseDate() != null && a.getWarrantyMonths() != null) {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(a.getPurchaseDate());
                cal.add(java.util.Calendar.MONTH, a.getWarrantyMonths());
                req.setAttribute("expiryDate_" + a.getId(), sdf.format(cal.getTime()));
            }
        }
        int count = assetService.countExpiryWarning();
        req.setAttribute("expiryWarningList", list);
        req.setAttribute("expiryWarningCount", count);
        req.getRequestDispatcher("/WEB-INF/views/expiration_warning.jsp").forward(req, resp);
    }
}