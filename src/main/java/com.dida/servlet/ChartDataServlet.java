package com.dida.servlet;

import com.dida.service.AssetService;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/chart-data")
public class ChartDataServlet extends HttpServlet {

    private AssetService assetService = new AssetService();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> categoryStat = assetService.getCategoryStat();
            List<Map<String, Object>> statusStat = assetService.getStatusStat();
            List<Map<String, Object>> monthlyTrend = assetService.getMonthlyTrend();

            Map<String, Object> data = new HashMap<>();
            data.put("categoryStat", categoryStat);
            data.put("statusStat", statusStat);
            data.put("monthlyTrend", monthlyTrend);

            result.put("code", 200);
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "图表数据加载失败：" + e.getMessage());
        }

        PrintWriter out = resp.getWriter();
        out.print(objectMapper.writeValueAsString(result));
        out.flush();
    }
}