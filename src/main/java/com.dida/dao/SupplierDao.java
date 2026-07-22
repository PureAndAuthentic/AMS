package com.dida.dao;

import com.dida.pojo.PageBean;
import com.dida.pojo.Supplier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;

public class SupplierDao extends BaseDao<Supplier> {

    private static final RowMapper<Supplier> SUPPLIER_ROW_MAPPER = (rs, rowNum) -> {
        Supplier s = new Supplier();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setContact(rs.getString("contact"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setStatus(rs.getInt("status"));
        s.setCreateTime(rs.getTimestamp("create_time"));
        return s;
    };

    public PageBean<Supplier> findByPage(int page, int pageSize, String keyword) {
        String countSql = "SELECT COUNT(*) FROM supplier WHERE 1=1";
        String dataSql = "SELECT * FROM supplier WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            countSql += " AND (name LIKE ? OR contact LIKE ? OR phone LIKE ?)";
            dataSql += " AND (name LIKE ? OR contact LIKE ? OR phone LIKE ?) ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{like, like, like},
                    dataSql, new Object[]{like, like, like},
                    SUPPLIER_ROW_MAPPER);
        } else {
            dataSql += " ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{},
                    dataSql, new Object[]{},
                    SUPPLIER_ROW_MAPPER);
        }
    }

    public List<Supplier> findByKeyword(String keyword) {
        String sql;
        Object[] args;
        if (keyword == null || keyword.trim().isEmpty()) {
            sql = "SELECT * FROM supplier ORDER BY id DESC";
            args = new Object[]{};
        } else {
            String like = "%" + keyword.trim() + "%";
            sql = "SELECT * FROM supplier WHERE name LIKE ? OR contact LIKE ? OR phone LIKE ? ORDER BY id DESC";
            args = new Object[]{like, like, like};
        }
        return super.query(sql, SUPPLIER_ROW_MAPPER, args);
    }

    public Supplier findById(Integer id) {
        String sql = "SELECT * FROM supplier WHERE id = ?";
        return super.queryForObject(sql, SUPPLIER_ROW_MAPPER, id);
    }

    public void save(Supplier supplier) {
        if (supplier.getId() == null) {
            String sql = "INSERT INTO supplier (name, contact, phone, address, status, create_time) VALUES (?, ?, ?, ?, ?, NOW())";
            Number key = super.insertWithGeneratedKey(sql,
                    supplier.getName(),
                    supplier.getContact(),
                    supplier.getPhone(),
                    supplier.getAddress(),
                    supplier.getStatus() != null ? supplier.getStatus() : 1
            );
            if (key != null) supplier.setId(key.intValue());
        } else {
            String sql = "UPDATE supplier SET name=?, contact=?, phone=?, address=?, status=? WHERE id=?";
            super.update(sql,
                    supplier.getName(),
                    supplier.getContact(),
                    supplier.getPhone(),
                    supplier.getAddress(),
                    supplier.getStatus(),
                    supplier.getId()
            );
        }
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM supplier WHERE id = ?";
        super.update(sql, id);
    }
}