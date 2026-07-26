package com.dida.service;

import com.dida.dao.AssetDao;
import com.dida.pojo.Asset;
import com.dida.pojo.PageBean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssetService extends BaseService<Asset> {

    private AssetDao assetDao = new AssetDao();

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
        assetDao.save(asset);
    }

    /**
     * 逻辑删除：将状态改为已报废（4）
     */
    @Override
    public void deleteById(Integer id) {
        Asset asset = findById(id);
        if (asset != null) {
            asset.setStatus(4);
            assetDao.save(asset);
        }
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
        assetDao.save(asset);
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
        assetDao.save(asset);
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
        assetDao.save(asset);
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
        assetDao.save(asset);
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

    /**
     * 为指定资产添加一个扩展属性（键值对）
     */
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
        assetDao.save(asset);
    }

    /**
     * 获取所有资产下拉选项（id, name）
     */
    public List<Map<String, Object>> findAllOptions() {
        return assetDao.findAllOptions();
    }
}