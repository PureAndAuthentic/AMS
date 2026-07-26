package com.dida.dao;

import com.dida.pojo.Asset;
import com.dida.pojo.PageBean;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Map;

public class AssetDao extends BaseDao<Asset> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final RowMapper<Asset> ASSET_ROW_MAPPER = (rs, rowNum) -> {
        Asset a = new Asset();
        a.setId(rs.getInt("id"));
        a.setCode(rs.getString("code"));
        a.setName(rs.getString("name"));
        a.setCategoryId(rs.getInt("category_id"));
        a.setSupplierId(rs.getInt("supplier_id"));
        a.setCurrentQuantity(rs.getInt("current_quantity"));
        a.setSafetyQuantity(rs.getInt("safety_quantity"));
        a.setPurchaseDate(rs.getDate("purchase_date"));
        a.setWarrantyMonths(rs.getInt("warranty_months"));
        a.setStatus(rs.getInt("status"));
        a.setCreateTime(rs.getTimestamp("create_time"));
        a.setCategoryName(rs.getString("category_name"));
        a.setSupplierName(rs.getString("supplier_name"));
        // 解析 extra JSON 字段
        String extraJson = rs.getString("extra");
        if (extraJson != null && !extraJson.isEmpty()) {
            try {
                a.setExtra(objectMapper.readValue(extraJson, Map.class));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("解析 extra JSON 失败", e);
            }
        } else {
            a.setExtra(null);
        }
        return a;
    };

    public PageBean<Asset> findByPage(int page, int pageSize, String keyword) {
        String selectFields = "a.*, c.name AS category_name, s.name AS supplier_name";
        String fromClause = "FROM asset a " +
                "LEFT JOIN category c ON a.category_id = c.id " +
                "LEFT JOIN supplier s ON a.supplier_id = s.id";

        String countSql = "SELECT COUNT(*) " + fromClause + " WHERE 1=1";
        String dataSql = "SELECT " + selectFields + " " + fromClause + " WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            countSql += " AND (a.code LIKE ? OR a.name LIKE ?)";
            dataSql += " AND (a.code LIKE ? OR a.name LIKE ?) ORDER BY a.id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{like, like},
                    dataSql, new Object[]{like, like},
                    ASSET_ROW_MAPPER);
        } else {
            dataSql += " ORDER BY a.id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{},
                    dataSql, new Object[]{},
                    ASSET_ROW_MAPPER);
        }
    }

    public Asset findById(Integer id) {
        String sql = "SELECT a.*, c.name AS category_name, s.name AS supplier_name " +
                "FROM asset a " +
                "LEFT JOIN category c ON a.category_id = c.id " +
                "LEFT JOIN supplier s ON a.supplier_id = s.id " +
                "WHERE a.id = ?";
        return super.queryForObject(sql, ASSET_ROW_MAPPER, id);
    }

    public void save(Asset asset) {
        String extraJson = null;
        if (asset.getExtra() != null && !asset.getExtra().isEmpty()) {
            try {
                extraJson = objectMapper.writeValueAsString(asset.getExtra());
            } catch (JsonProcessingException e) {
                throw new RuntimeException("序列化 extra 失败", e);
            }
        }

        if (asset.getId() == null) {
            String sql = "INSERT INTO asset (code, name, category_id, supplier_id, current_quantity, " +
                    "safety_quantity, purchase_date, warranty_months, status, extra, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    asset.getCode(),
                    asset.getName(),
                    asset.getCategoryId(),
                    asset.getSupplierId(),
                    asset.getCurrentQuantity(),
                    asset.getSafetyQuantity(),
                    asset.getPurchaseDate() != null ? new java.sql.Date(asset.getPurchaseDate().getTime()) : null,
                    asset.getWarrantyMonths(),
                    asset.getStatus(),
                    extraJson
            );
            if (key != null) asset.setId(key.intValue());
        } else {
            String sql = "UPDATE asset SET code=?, name=?, category_id=?, supplier_id=?, current_quantity=?, " +
                    "safety_quantity=?, purchase_date=?, warranty_months=?, status=?, extra=? WHERE id=?";
            super.update(sql,
                    asset.getCode(),
                    asset.getName(),
                    asset.getCategoryId(),
                    asset.getSupplierId(),
                    asset.getCurrentQuantity(),
                    asset.getSafetyQuantity(),
                    asset.getPurchaseDate() != null ? new java.sql.Date(asset.getPurchaseDate().getTime()) : null,
                    asset.getWarrantyMonths(),
                    asset.getStatus(),
                    extraJson,
                    asset.getId()
            );
        }
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM asset WHERE id = ?";
        super.update(sql, id);
    }

    public String findMaxCode() {
        String sql = "SELECT MAX(code) FROM asset";
        return getJdbcTemplate().queryForObject(sql, String.class);
    }

    // ================== Dashboard 统计 ==================
    public int countTotalAssets() {
        String sql = "SELECT COUNT(*) FROM asset WHERE status != 4";
        return getJdbcTemplate().queryForObject(sql, Integer.class);
    }

    // ================== 库存预警 ==================
    public List<Asset> findStockWarningAssets() {
        String sql = "SELECT a.*, c.name AS category_name, s.name AS supplier_name " +
                "FROM asset a " +
                "LEFT JOIN category c ON a.category_id = c.id " +
                "LEFT JOIN supplier s ON a.supplier_id = s.id " +
                "WHERE a.current_quantity < a.safety_quantity AND a.status != 4";
        return super.query(sql, ASSET_ROW_MAPPER);
    }

    public int countStockWarning() {
        String sql = "SELECT COUNT(*) FROM asset WHERE current_quantity < safety_quantity AND status != 4";
        return getJdbcTemplate().queryForObject(sql, Integer.class);
    }

    // ================== 到期预警 ==================
    public List<Asset> findExpiryWarningAssets() {
        String sql = "SELECT a.*, c.name AS category_name, s.name AS supplier_name " +
                "FROM asset a " +
                "LEFT JOIN category c ON a.category_id = c.id " +
                "LEFT JOIN supplier s ON a.supplier_id = s.id " +
                "WHERE DATE_ADD(a.purchase_date, INTERVAL a.warranty_months MONTH) < DATE_ADD(CURDATE(), INTERVAL 1 MONTH) " +
                "AND a.status != 4";
        return super.query(sql, ASSET_ROW_MAPPER);
    }

    public int countExpiryWarning() {
        String sql = "SELECT COUNT(*) FROM asset " +
                "WHERE DATE_ADD(purchase_date, INTERVAL warranty_months MONTH) < DATE_ADD(CURDATE(), INTERVAL 1 MONTH) " +
                "AND status != 4";
        return getJdbcTemplate().queryForObject(sql, Integer.class);
    }

    // ================== 图表统计数据 ==================
    public List<Map<String, Object>> getCategoryStat() {
        String sql = "SELECT c.name AS name, COUNT(a.id) AS value " +
                "FROM asset a " +
                "INNER JOIN category c ON a.category_id = c.id " +
                "WHERE a.status != 4 " +
                "GROUP BY c.id, c.name " +
                "ORDER BY value DESC";
        return getJdbcTemplate().queryForList(sql);
    }

    public List<Map<String, Object>> getStatusStat() {
        String sql = "SELECT " +
                "CASE a.status " +
                "WHEN 1 THEN '在库' " +
                "WHEN 2 THEN '已领用' " +
                "WHEN 3 THEN '维修中' " +
                "WHEN 4 THEN '已报废' " +
                "ELSE '未知' END AS name, " +
                "COUNT(*) AS value " +
                "FROM asset a " +
                "GROUP BY a.status " +
                "ORDER BY a.status";
        return getJdbcTemplate().queryForList(sql);
    }

    public List<Map<String, Object>> getMonthlyTrend() {
        String sql = "SELECT DATE_FORMAT(a.create_time, '%Y-%m') AS month, COUNT(*) AS value " +
                "FROM asset a " +
                "WHERE a.status != 4 " +
                "GROUP BY DATE_FORMAT(a.create_time, '%Y-%m') " +
                "ORDER BY month ASC";
        return getJdbcTemplate().queryForList(sql);
    }

    // ================== 新增：获取所有资产下拉选项 ==================
    public List<Map<String, Object>> findAllOptions() {
        String sql = "SELECT id, name FROM asset ORDER BY id";
        return getJdbcTemplate().queryForList(sql);
    }
}