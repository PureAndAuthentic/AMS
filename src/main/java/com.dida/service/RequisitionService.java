package com.dida.service;

import com.dida.dao.RequisitionDao;
import com.dida.pojo.PageBean;
import com.dida.pojo.RequisitionRegistration;
import com.dida.pojo.RequisitionRegistrationDetails;
import com.dida.utils.JdbcTemplateHolder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class RequisitionService extends BaseService<RequisitionRegistration> {

    private RequisitionDao dao = new RequisitionDao();
    private AssetService assetService = new AssetService();

    @Override
    public PageBean<RequisitionRegistration> findByPage(int page, int pageSize, String keyword) {
        return dao.findByPage(page, pageSize, keyword);
    }

    @Override
    public RequisitionRegistration findById(Integer id) {
        return dao.findMasterById(id);
    }

    @Override
    public void save(RequisitionRegistration entity) {
        dao.saveMaster(entity);
    }

    @Override
    public void deleteById(Integer id) {
        dao.deleteDetailsByMasterId(id);
        dao.deleteMasterById(id);
    }

    public List<RequisitionRegistrationDetails> findDetailsByMasterId(Integer masterId) {
        return dao.findDetailsByMasterId(masterId);
    }

    public void saveMasterWithDetails(RequisitionRegistration master, List<RequisitionRegistrationDetails> details) {
        JdbcTemplateHolder.beginTransaction();
        try {
            int total = details.stream().mapToInt(RequisitionRegistrationDetails::getQuantity).sum();
            master.setTotalQuantity(total);
            dao.saveMaster(master);
            Integer masterId = master.getId();
            if (masterId == null) throw new RuntimeException("保存主表失败，未生成ID");

            dao.deleteDetailsByMasterId(masterId);
            for (RequisitionRegistrationDetails d : details) {
                d.setRequisitionRegistrationId(masterId);
                dao.saveDetail(d);
                assetService.updateStockForRequisition(d.getAssetId(), d.getQuantity());
            }
            dao.saveMaster(master);
            JdbcTemplateHolder.commitTransaction();
        } catch (Exception e) {
            JdbcTemplateHolder.rollbackTransaction();
            throw new RuntimeException("保存领用单失败：" + e.getMessage(), e);
        }
    }

    public String generateRequisitionNo() {
        String prefix = "LY" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        String max = dao.findMaxRequisitionNo(prefix);
        if (max == null) return prefix + "0001";
        int seq = Integer.parseInt(max.substring(max.length() - 4)) + 1;
        return prefix + String.format("%04d", seq);
    }

    public void returnRequisition(Integer id) {
        JdbcTemplateHolder.beginTransaction();
        try {
            RequisitionRegistration r = dao.findMasterById(id);
            if (r == null) throw new RuntimeException("单据不存在");
            if (r.getStatus() == 1) throw new RuntimeException("该单据已归还");
            r.setStatus(1);
            r.setActualReturnTime(new Date());
            dao.saveMaster(r);

            List<RequisitionRegistrationDetails> details = dao.findDetailsByMasterId(id);
            for (RequisitionRegistrationDetails d : details) {
                assetService.updateStockForReturn(d.getAssetId(), d.getQuantity());
            }
            JdbcTemplateHolder.commitTransaction();
        } catch (Exception e) {
            JdbcTemplateHolder.rollbackTransaction();
            throw new RuntimeException("归还失败：" + e.getMessage(), e);
        }
    }

    // ================== Dashboard 统计 ==================
    public int countPending() {
        return dao.countPending();
    }

    public List<RequisitionRegistration> findRecentList(int limit) {
        return dao.findRecentList(limit);
    }
}