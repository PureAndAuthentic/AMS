package com.dida.dao;

import com.dida.pojo.PageBean;
import com.dida.pojo.RequisitionRegistration;
import com.dida.pojo.RequisitionRegistrationDetails;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class RequisitionDao extends BaseDao<RequisitionRegistration> {

    private static final RowMapper<RequisitionRegistration> MASTER_ROW_MAPPER = (rs, rowNum) -> {
        RequisitionRegistration r = new RequisitionRegistration();
        r.setId(rs.getInt("id"));
        r.setRequisitionNo(rs.getString("requisition_no"));
        r.setRecipient(rs.getString("recipient"));
        r.setPhone(rs.getString("phone"));
        r.setTotalQuantity(rs.getInt("total_quantity"));
        r.setExpectedReturnTime(rs.getDate("expected_return_time"));
        r.setActualReturnTime(rs.getTimestamp("actual_return_time"));
        r.setStatus(rs.getInt("status"));
        r.setCreateTime(rs.getTimestamp("create_time"));
        r.setUpdateTime(rs.getTimestamp("update_time"));
        return r;
    };

    private static final RowMapper<RequisitionRegistrationDetails> DETAIL_ROW_MAPPER = (rs, rowNum) -> {
        RequisitionRegistrationDetails d = new RequisitionRegistrationDetails();
        d.setId(rs.getInt("id"));
        d.setRequisitionRegistrationId(rs.getInt("requisition_registration_id"));
        d.setAssetId(rs.getInt("asset_id"));
        d.setQuantity(rs.getInt("quantity"));
        d.setUnit(rs.getString("unit"));
        d.setCreateTime(rs.getTimestamp("create_time"));
        try {
            d.setAssetCode(rs.getString("asset_code"));
            d.setAssetName(rs.getString("asset_name"));
        } catch (Exception ignored) {}
        return d;
    };

    // ================== 主表操作 ==================
    public PageBean<RequisitionRegistration> findByPage(int page, int pageSize, String keyword) {
        String countSql = "SELECT COUNT(*) FROM requisition_registration WHERE 1=1";
        String dataSql = "SELECT * FROM requisition_registration WHERE 1=1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            countSql += " AND (requisition_no LIKE ? OR recipient LIKE ?)";
            dataSql += " AND (requisition_no LIKE ? OR recipient LIKE ?) ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize, countSql, new Object[]{like, like},
                    dataSql, new Object[]{like, like}, MASTER_ROW_MAPPER);
        } else {
            dataSql += " ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize, countSql, new Object[]{},
                    dataSql, new Object[]{}, MASTER_ROW_MAPPER);
        }
    }

    public RequisitionRegistration findMasterById(Integer id) {
        String sql = "SELECT * FROM requisition_registration WHERE id = ?";
        return super.queryForObject(sql, MASTER_ROW_MAPPER, id);
    }

    public void saveMaster(RequisitionRegistration master) {
        if (master.getId() == null) {
            String sql = "INSERT INTO requisition_registration (requisition_no, recipient, phone, total_quantity, " +
                    "expected_return_time, actual_return_time, status, create_time, update_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    master.getRequisitionNo(), master.getRecipient(), master.getPhone(),
                    master.getTotalQuantity(), master.getExpectedReturnTime(),
                    master.getActualReturnTime(), master.getStatus());
            if (key != null) master.setId(key.intValue());
        } else {
            String sql = "UPDATE requisition_registration SET requisition_no=?, recipient=?, phone=?, total_quantity=?, " +
                    "expected_return_time=?, actual_return_time=?, status=?, update_time=NOW() WHERE id=?";
            super.update(sql, master.getRequisitionNo(), master.getRecipient(), master.getPhone(),
                    master.getTotalQuantity(), master.getExpectedReturnTime(),
                    master.getActualReturnTime(), master.getStatus(), master.getId());
        }
    }

    public void deleteMasterById(Integer id) {
        String sql = "DELETE FROM requisition_registration WHERE id = ?";
        super.update(sql, id);
    }

    public String findMaxRequisitionNo(String prefix) {
        String sql = "SELECT MAX(requisition_no) FROM requisition_registration WHERE requisition_no LIKE ?";
        return getJdbcTemplate().queryForObject(sql, String.class, prefix + "%");
    }

    // ================== 明细操作 ==================
    public List<RequisitionRegistrationDetails> findDetailsByMasterId(Integer masterId) {
        String sql = "SELECT d.*, a.code AS asset_code, a.name AS asset_name " +
                "FROM requisition_registration_details d " +
                "LEFT JOIN asset a ON d.asset_id = a.id " +
                "WHERE d.requisition_registration_id = ? ORDER BY d.id";
        return getJdbcTemplate().query(sql, DETAIL_ROW_MAPPER, masterId);
    }

    public void saveDetail(RequisitionRegistrationDetails detail) {
        if (detail.getId() == null) {
            String sql = "INSERT INTO requisition_registration_details (requisition_registration_id, asset_id, quantity, unit, create_time) " +
                    "VALUES (?, ?, ?, ?, NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    detail.getRequisitionRegistrationId(), detail.getAssetId(),
                    detail.getQuantity(), detail.getUnit());
            if (key != null) detail.setId(key.intValue());
        } else {
            String sql = "UPDATE requisition_registration_details SET requisition_registration_id=?, asset_id=?, quantity=?, unit=? WHERE id=?";
            super.update(sql, detail.getRequisitionRegistrationId(), detail.getAssetId(),
                    detail.getQuantity(), detail.getUnit(), detail.getId());
        }
    }

    public void deleteDetailsByMasterId(Integer masterId) {
        String sql = "DELETE FROM requisition_registration_details WHERE requisition_registration_id = ?";
        super.update(sql, masterId);
    }

    public void deleteDetailById(Integer id) {
        String sql = "DELETE FROM requisition_registration_details WHERE id = ?";
        super.update(sql, id);
    }

    // ================== Dashboard 统计 ==================
    public int countPending() {
        String sql = "SELECT COUNT(*) FROM requisition_registration WHERE status = 0";
        return getJdbcTemplate().queryForObject(sql, Integer.class);
    }

    public List<RequisitionRegistration> findRecentList(int limit) {
        String sql = "SELECT * FROM requisition_registration ORDER BY create_time DESC LIMIT ?";
        return query(sql, MASTER_ROW_MAPPER, limit);
    }
}