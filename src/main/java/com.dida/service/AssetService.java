package com.dida.service;

import com.dida.dao.AssetDao;
import com.dida.pojo.Asset;
import com.dida.pojo.OperationLog;
import com.dida.pojo.PageBean;
import com.dida.utils.UserContext;

import java.lang.reflect.Field;
import java.util.*;

public class AssetService extends BaseService<Asset> {

    private AssetDao assetDao = new AssetDao();
    private OperationLogService logService = new OperationLogService();

    @Override
    public PageBean<Asset> findByPage(int page, int pageSize, String keyword) {
        return assetDao.findByPage(page, pageSize, keyword);
    }

    @Override
    public Asset findById(Integer id) {
        return assetDao.findById(id);
    }

    @Override
    public void save(Asset asset) {
        // 判断是新增还是更新
        boolean isUpdate = asset.getId() != null && findById(asset.getId()) != null;

        // 如果是更新，先获取旧实体
        Asset oldAsset = null;
        if (isUpdate) {
            oldAsset = findById(asset.getId());
        }

        // 执行保存
        assetDao.save(asset);

        // 记录日志
        String operator = UserContext.getCurrentUser();
        if (operator == null) operator = "system";

        String tableName = "asset";
        Integer recordId = asset.getId();

        if (!isUpdate) {
            // 新增
            OperationLog log = new OperationLog();
            log.setOperator(operator);
            log.setOperationType("I");
            log.setTableName(tableName);
            log.setRecordId(recordId);
            log.setFieldName(null);
            log.setOldValue(null);
            log.setNewValue(null);
            log.setRemark("新增资产");
            logService.saveLog(log);
        } else {
            // 更新：对比字段变化
            try {
                Class<?> clazz = Asset.class;
                Field[] fields = clazz.getDeclaredFields();
                for (Field field : fields) {
                    field.setAccessible(true);
                    // 跳过某些字段
                    String fieldName = field.getName();
                    if ("id".equals(fieldName) || "createTime".equals(fieldName) ||
                            "categoryName".equals(fieldName) || "supplierName".equals(fieldName) ||
                            "extra".equals(fieldName)) {
                        continue;
                    }
                    Object oldVal = field.get(oldAsset);
                    Object newVal = field.get(asset);
                    // 如果值不相同（处理 null）
                    if (!Objects.equals(oldVal, newVal)) {
                        OperationLog log = new OperationLog();
                        log.setOperator(operator);
                        log.setOperationType("U");
                        log.setTableName(tableName);
                        log.setRecordId(recordId);
                        log.setFieldName(fieldName);
                        log.setOldValue(oldVal != null ? oldVal.toString() : null);
                        log.setNewValue(newVal != null ? newVal.toString() : null);
                        log.setRemark("更新字段");
                        logService.saveLog(log);
                    }
                }
                // 单独处理 extra 字段（Map 对比）
                Map<String, Object> oldExtra = oldAsset.getExtra();
                Map<String, Object> newExtra = asset.getExtra();
                if (!Objects.equals(oldExtra, newExtra)) {
                    // 简单记录整体变化，也可做更细粒度
                    OperationLog log = new OperationLog();
                    log.setOperator(operator);
                    log.setOperationType("U");
                    log.setTableName(tableName);
                    log.setRecordId(recordId);
                    log.setFieldName("extra");
                    log.setOldValue(oldExtra != null ? oldExtra.toString() : null);
                    log.setNewValue(newExtra != null ? newExtra.toString() : null);
                    log.setRemark("更新扩展属性");
                    logService.saveLog(log);
                }
            } catch (Exception e) {
                e.printStackTrace();
                // 记录失败不影响主业务，仅打印异常
            }
        }
    }

    /**
     * 逻辑删除：将状态改为已报废（4）
     * 同时记录删除日志
     */
    @Override
    public void deleteById(Integer id) {
        Asset asset = findById(id);
        if (asset == null) return;
        // 记录删除日志（修改前记录）
        String operator = UserContext.getCurrentUser();
        if (operator == null) operator = "system";
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setOperationType("D");
        log.setTableName("asset");
        log.setRecordId(id);
        log.setFieldName(null);
        log.setOldValue(null);
        log.setNewValue(null);
        log.setRemark("删除资产（逻辑删除，状态改为4）");
        logService.saveLog(log);

        // 执行逻辑删除
        asset.setStatus(4);
        assetDao.save(asset);
    }

    public String findMaxCode() {
        return assetDao.findMaxCode();
    }

    // ================== 库存与状态联动方法 ==================

    public void updateStockForRequisition(Integer assetId, Integer quantity) {
        Asset asset = findById(assetId);
        if (asset == null) throw new RuntimeException("资产不存在");
        if (asset.getStatus() == 4) throw new RuntimeException("资产已报废，不可领用");
        int newQty = asset.getCurrentQuantity() - quantity;
        if (newQty < 0) throw new RuntimeException("库存不足，当前库存：" + asset.getCurrentQuantity() + "，需领用：" + quantity);
        asset.setCurrentQuantity(newQty);
        if (newQty == 0) {
            asset.setStatus(2);
        } else {
            asset.setStatus(1);
        }
        // 此处调用 save 会记录变更日志
        save(asset);
    }

    public void updateStockForReturn(Integer assetId, Integer quantity) {
        Asset asset = findById(assetId);
        if (asset == null) throw new RuntimeException("资产不存在");
        if (asset.getStatus() == 4) throw new RuntimeException("资产已报废，不可归还");
        int newQty = asset.getCurrentQuantity() + quantity;
        asset.setCurrentQuantity(newQty);
        if (asset.getStatus() == 2 && newQty > 0) {
            asset.setStatus(1);
        }
        save(asset);
    }

    public void updateStockForMaintenance(Integer assetId, Integer quantity) {
        Asset asset = findById(assetId);
        if (asset == null) throw new RuntimeException("资产不存在");
        if (asset.getStatus() == 4) throw new RuntimeException("资产已报废，不可维修");
        int newQty = asset.getCurrentQuantity() - quantity;
        if (newQty < 0) throw new RuntimeException("库存不足");
        asset.setCurrentQuantity(newQty);
        if (newQty == 0) {
            asset.setStatus(3);
        } else {
            asset.setStatus(1);
        }
        save(asset);
    }

    public void updateStockForRepairComplete(Integer assetId, Integer quantity) {
        Asset asset = findById(assetId);
        if (asset == null) throw new RuntimeException("资产不存在");
        if (asset.getStatus() == 4) throw new RuntimeException("资产已报废，不可恢复");
        int newQty = asset.getCurrentQuantity() + quantity;
        asset.setCurrentQuantity(newQty);
        if (asset.getStatus() == 3 && newQty > 0) {
            asset.setStatus(1);
        }
        save(asset);
    }

    // ================== Dashboard 查询 ==================

    public int countTotalAssets() {
        return assetDao.countTotalAssets();
    }

    public List<Asset> findStockWarningAssets() {
        return assetDao.findStockWarningAssets();
    }

    public int countStockWarning() {
        return assetDao.countStockWarning();
    }

    public List<Asset> findExpiryWarningAssets() {
        return assetDao.findExpiryWarningAssets();
    }

    public int countExpiryWarning() {
        return assetDao.countExpiryWarning();
    }

    // ================== 图表统计数据 ==================

    public List<Map<String, Object>> getCategoryStat() {
        return assetDao.getCategoryStat();
    }

    public List<Map<String, Object>> getStatusStat() {
        return assetDao.getStatusStat();
    }

    public List<Map<String, Object>> getMonthlyTrend() {
        return assetDao.getMonthlyTrend();
    }

    // ================== 动态属性管理 ==================

    public void addExtra(Integer assetId, String key, String value) {
        Asset asset = findById(assetId);
        if (asset == null) {
            throw new RuntimeException("资产不存在");
        }
        Map<String, Object> extra = asset.getExtra();
        if (extra == null) {
            extra = new HashMap<>();
        }
        extra.put(key, value);
        asset.setExtra(extra);
        save(asset);
    }

    public List<Map<String, Object>> findAllOptions() {
        return assetDao.findAllOptions();
    }
}