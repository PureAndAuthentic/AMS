package com.dida.servlet;

import com.dida.pojo.RequisitionRegistration;
import com.dida.pojo.RequisitionRegistrationDetails;
import com.dida.pojo.PageBean;
import com.dida.service.RequisitionService;
import com.dida.service.AssetService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/requisition/*")
public class RequisitionServlet extends BaseServlet {

    private RequisitionService service = new RequisitionService();
    private AssetService assetService = new AssetService();

    public String list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int page = 1, pageSize = 5;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (NumberFormatException ignored) {}
        try { pageSize = Integer.parseInt(req.getParameter("pageSize")); } catch (NumberFormatException ignored) {}
        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";
        PageBean<RequisitionRegistration> pageBean = service.findByPage(page, pageSize, keyword);
        req.setAttribute("pageBean", pageBean);
        req.setAttribute("list", pageBean.getList());
        req.setAttribute("currentPage", pageBean.getPageNum());
        req.setAttribute("totalPage", pageBean.getTotalPage());
        req.setAttribute("totalCount", pageBean.getTotalCount());
        req.setAttribute("keyword", keyword);
        return "requisition_registration_list.jsp";
    }

    public String edit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        RequisitionRegistration master = null;
        List<RequisitionRegistrationDetails> details = new ArrayList<>();
        if (idStr != null && !idStr.isEmpty()) {
            int id = Integer.parseInt(idStr);
            master = service.findById(id);
            details = service.findDetailsByMasterId(id);
        }
        if (master == null) {
            master = new RequisitionRegistration();
            master.setRequisitionNo(service.generateRequisitionNo());
            master.setStatus(0);
        }
        req.setAttribute("master", master);
        req.setAttribute("details", details);
        req.setAttribute("assetList", assetService.findByPage(1, 999, "").getList());
        return "requisition_registration_form.jsp";
    }

    public String delete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            service.deleteById(Integer.parseInt(idStr));
        }
        return "redirect:requisition/list";
    }

    public String save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        String requisitionNo = req.getParameter("requisitionNo");
        String recipient = req.getParameter("recipient");
        String phone = req.getParameter("phone");
        String expectedReturnTimeStr = req.getParameter("expectedReturnTime");
        String statusStr = req.getParameter("status");

        RequisitionRegistration master = new RequisitionRegistration();
        if (idStr != null && !idStr.isEmpty()) master.setId(Integer.parseInt(idStr));
        master.setRequisitionNo(requisitionNo);
        master.setRecipient(recipient);
        master.setPhone(phone);
        if (expectedReturnTimeStr != null && !expectedReturnTimeStr.isEmpty()) {
            try {
                master.setExpectedReturnTime(new SimpleDateFormat("yyyy-MM-dd").parse(expectedReturnTimeStr));
            } catch (ParseException ignored) {}
        }
        master.setStatus(statusStr != null ? Integer.parseInt(statusStr) : 0);

        String[] assetIds = req.getParameterValues("assetId");
        String[] quantities = req.getParameterValues("quantity");
        String[] units = req.getParameterValues("unit");
        List<RequisitionRegistrationDetails> details = new ArrayList<>();
        if (assetIds != null) {
            for (int i = 0; i < assetIds.length; i++) {
                if (assetIds[i] != null && !assetIds[i].isEmpty()) {
                    RequisitionRegistrationDetails d = new RequisitionRegistrationDetails();
                    d.setAssetId(Integer.parseInt(assetIds[i]));
                    d.setQuantity(Integer.parseInt(quantities[i]));
                    d.setUnit(units[i]);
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
            return "requisition_registration_form.jsp";
        }
        return "redirect:requisition/list";
    }

    public String detail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) return "redirect:requisition/list";
        int id = Integer.parseInt(idStr);
        RequisitionRegistration master = service.findById(id);
        List<RequisitionRegistrationDetails> details = service.findDetailsByMasterId(id);
        req.setAttribute("master", master);
        req.setAttribute("details", details);
        return "requisition_registration_details.jsp";
    }

    // ==================== 归还接口 ====================
    public String requisitionReturn(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            service.returnRequisition(Integer.parseInt(idStr));
        }
        return "redirect:requisition/list";
    }
}