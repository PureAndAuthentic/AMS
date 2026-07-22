package com.dida.service;

import com.dida.dao.MaintenanceDao;
import com.dida.pojo.MaintenanceOrder;
import com.dida.pojo.MaintenanceOrderDetails;
import com.dida.pojo.PageBean;
import com.dida.utils.JdbcTemplateHolder;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MaintenanceService extends BaseService<MaintenanceOrder> {

    private MaintenanceDao dao = new MaintenanceDao();
    private AssetService assetService = new AssetService();

    @Override
    public PageBean<MaintenanceOrder> findByPage(int page, int pageSize, String keyword) {
        return dao.findByPage(page, pageSize, keyword);
    }

    @Override
    public MaintenanceOrder findById(Integer id) {
        return dao.findMasterById(id);
    }

    @Override
    public void save(MaintenanceOrder entity) {
        dao.saveMaster(entity);
    }

    @Override
    public void deleteById(Integer id) {
        dao.deleteDetailsByMasterId(id);
        dao.deleteMasterById(id);
    }

    public List<MaintenanceOrderDetails> findDetailsByMasterId(Integer masterId) {
        return dao.findDetailsByMasterId(masterId);
    }

    public void saveMasterWithDetails(MaintenanceOrder master, List<MaintenanceOrderDetails> details) {
        JdbcTemplateHolder.beginTransaction();
        try {
            BigDecimal totalAmount = BigDecimal.ZERO;
            BigDecimal totalDuration = BigDecimal.ZERO;
            for (MaintenanceOrderDetails d : details) {
                if (d.getCost() != null) totalAmount = totalAmount.add(d.getCost());
                if (d.getRepairDuration() != null) totalDuration = totalDuration.add(d.getRepairDuration());
            }
            master.setTotalAmount(totalAmount);
            master.setRepairDuration(totalDuration);

            dao.saveMaster(master);
            Integer masterId = master.getId();
            if (masterId == null) throw new RuntimeException("保存主表失败");

            dao.deleteDetailsByMasterId(masterId);
            for (MaintenanceOrderDetails d : details) {
                d.setMaintenanceOrderId(masterId);
                dao.saveDetail(d);
                assetService.updateStockForMaintenance(d.getAssetId(), d.getQuantity());
            }
            dao.saveMaster(master);
            JdbcTemplateHolder.commitTransaction();
        } catch (Exception e) {
            JdbcTemplateHolder.rollbackTransaction();
            throw new RuntimeException("保存维修单失败：" + e.getMessage(), e);
        }
    }

    public String generateMaintenanceOrderNo() {
        String prefix = "WX" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        String max = dao.findMaxMaintenanceOrderNo(prefix);
        if (max == null) return prefix + "0001";
        int seq = Integer.parseInt(max.substring(max.length() - 4)) + 1;
        return prefix + String.format("%04d", seq);
    }

    public void completeMaintenance(Integer orderId) {
        JdbcTemplateHolder.beginTransaction();
        try {
            MaintenanceOrder master = dao.findMasterById(orderId);
            if (master == null) throw new RuntimeException("维修单不存在");
            if (master.getStatus() == 3) throw new RuntimeException("该维修单已完成");
            master.setStatus(3);
            dao.saveMaster(master);

            List<MaintenanceOrderDetails> details = dao.findDetailsByMasterId(orderId);
            for (MaintenanceOrderDetails d : details) {
                assetService.updateStockForRepairComplete(d.getAssetId(), d.getQuantity());
            }
            JdbcTemplateHolder.commitTransaction();
        } catch (Exception e) {
            JdbcTemplateHolder.rollbackTransaction();
            throw new RuntimeException("维修完成操作失败：" + e.getMessage(), e);
        }
    }

    // ================== Dashboard 统计 ==================
    public int countOngoing() {
        return dao.countOngoing();
    }

    public List<MaintenanceOrder> findRecentList(int limit) {
        return dao.findRecentList(limit);
    }
}