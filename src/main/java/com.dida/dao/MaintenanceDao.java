package com.dida.dao;

import com.dida.pojo.MaintenanceOrder;
import com.dida.pojo.MaintenanceOrderDetails;
import com.dida.pojo.PageBean;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class MaintenanceDao extends BaseDao<MaintenanceOrder> {

    private static final RowMapper<MaintenanceOrder> MASTER_ROW_MAPPER = (rs, rowNum) -> {
        MaintenanceOrder m = new MaintenanceOrder();
        m.setId(rs.getInt("id"));
        m.setMaintenanceOrderNo(rs.getString("maintenance_order_no"));
        m.setRepairTechnician(rs.getString("repair_technician"));
        m.setPhone(rs.getString("phone"));
        m.setRepairDuration(rs.getBigDecimal("repair_duration"));
        m.setTotalAmount(rs.getBigDecimal("total_amount"));
        m.setStatus(rs.getInt("status"));
        m.setRemark(rs.getString("remark"));
        m.setCreateTime(rs.getTimestamp("create_time"));
        m.setUpdateTime(rs.getTimestamp("update_time"));
        return m;
    };

    private static final RowMapper<MaintenanceOrderDetails> DETAIL_ROW_MAPPER = (rs, rowNum) -> {
        MaintenanceOrderDetails d = new MaintenanceOrderDetails();
        d.setId(rs.getInt("id"));
        d.setMaintenanceOrderId(rs.getInt("maintenance_order_id"));
        d.setAssetId(rs.getInt("asset_id"));
        d.setRepairContent(rs.getString("repair_content"));
        d.setQuantity(rs.getInt("quantity"));
        d.setUnit(rs.getString("unit"));
        d.setRepairDuration(rs.getBigDecimal("repair_duration"));
        d.setCost(rs.getBigDecimal("cost"));
        d.setCreateTime(rs.getTimestamp("create_time"));
        try {
            d.setAssetCode(rs.getString("asset_code"));
            d.setAssetName(rs.getString("asset_name"));
        } catch (Exception ignored) {}
        return d;
    };

    // ================== 主表操作 ==================
    public PageBean<MaintenanceOrder> findByPage(int page, int pageSize, String keyword) {
        String countSql = "SELECT COUNT(*) FROM maintenance_order WHERE 1=1";
        String dataSql = "SELECT * FROM maintenance_order WHERE 1=1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            countSql += " AND (maintenance_order_no LIKE ? OR repair_technician LIKE ?)";
            dataSql += " AND (maintenance_order_no LIKE ? OR repair_technician LIKE ?) ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize, countSql, new Object[]{like, like},
                    dataSql, new Object[]{like, like}, MASTER_ROW_MAPPER);
        } else {
            dataSql += " ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize, countSql, new Object[]{},
                    dataSql, new Object[]{}, MASTER_ROW_MAPPER);
        }
    }

    public MaintenanceOrder findMasterById(Integer id) {
        String sql = "SELECT * FROM maintenance_order WHERE id = ?";
        return super.queryForObject(sql, MASTER_ROW_MAPPER, id);
    }

    public void saveMaster(MaintenanceOrder master) {
        if (master.getId() == null) {
            String sql = "INSERT INTO maintenance_order (maintenance_order_no, repair_technician, phone, " +
                    "repair_duration, total_amount, status, remark, create_time, update_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    master.getMaintenanceOrderNo(), master.getRepairTechnician(), master.getPhone(),
                    master.getRepairDuration(), master.getTotalAmount(), master.getStatus(), master.getRemark());
            if (key != null) master.setId(key.intValue());
        } else {
            String sql = "UPDATE maintenance_order SET maintenance_order_no=?, repair_technician=?, phone=?, " +
                    "repair_duration=?, total_amount=?, status=?, remark=?, update_time=NOW() WHERE id=?";
            super.update(sql, master.getMaintenanceOrderNo(), master.getRepairTechnician(), master.getPhone(),
                    master.getRepairDuration(), master.getTotalAmount(), master.getStatus(), master.getRemark(),
                    master.getId());
        }
    }

    public void deleteMasterById(Integer id) {
        String sql = "DELETE FROM maintenance_order WHERE id = ?";
        super.update(sql, id);
    }

    public String findMaxMaintenanceOrderNo(String prefix) {
        String sql = "SELECT MAX(maintenance_order_no) FROM maintenance_order WHERE maintenance_order_no LIKE ?";
        return getJdbcTemplate().queryForObject(sql, String.class, prefix + "%");
    }

    // ================== 明细操作 ==================
    public List<MaintenanceOrderDetails> findDetailsByMasterId(Integer masterId) {
        String sql = "SELECT d.*, a.code AS asset_code, a.name AS asset_name " +
                "FROM maintenance_order_details d " +
                "LEFT JOIN asset a ON d.asset_id = a.id " +
                "WHERE d.maintenance_order_id = ? ORDER BY d.id";
        return getJdbcTemplate().query(sql, DETAIL_ROW_MAPPER, masterId);
    }

    public void saveDetail(MaintenanceOrderDetails detail) {
        if (detail.getId() == null) {
            String sql = "INSERT INTO maintenance_order_details (maintenance_order_id, asset_id, repair_content, " +
                    "quantity, unit, repair_duration, cost, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    detail.getMaintenanceOrderId(), detail.getAssetId(), detail.getRepairContent(),
                    detail.getQuantity(), detail.getUnit(), detail.getRepairDuration(), detail.getCost());
            if (key != null) detail.setId(key.intValue());
        } else {
            String sql = "UPDATE maintenance_order_details SET maintenance_order_id=?, asset_id=?, repair_content=?, " +
                    "quantity=?, unit=?, repair_duration=?, cost=? WHERE id=?";
            super.update(sql, detail.getMaintenanceOrderId(), detail.getAssetId(), detail.getRepairContent(),
                    detail.getQuantity(), detail.getUnit(), detail.getRepairDuration(), detail.getCost(),
                    detail.getId());
        }
    }

    public void deleteDetailsByMasterId(Integer masterId) {
        String sql = "DELETE FROM maintenance_order_details WHERE maintenance_order_id = ?";
        super.update(sql, masterId);
    }

    public void deleteDetailById(Integer id) {
        String sql = "DELETE FROM maintenance_order_details WHERE id = ?";
        super.update(sql, id);
    }

    // ================== Dashboard 统计 ==================
    public int countOngoing() {
        String sql = "SELECT COUNT(*) FROM maintenance_order WHERE status = 2";
        return getJdbcTemplate().queryForObject(sql, Integer.class);
    }

    public List<MaintenanceOrder> findRecentList(int limit) {
        String sql = "SELECT * FROM maintenance_order ORDER BY create_time DESC LIMIT ?";
        return query(sql, MASTER_ROW_MAPPER, limit);
    }
}