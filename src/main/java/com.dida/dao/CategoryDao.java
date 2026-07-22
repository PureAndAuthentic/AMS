package com.dida.dao;

import com.dida.pojo.Category;
import com.dida.pojo.PageBean;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;

public class CategoryDao extends BaseDao<Category> {

    private static final RowMapper<Category> CATEGORY_ROW_MAPPER = (rs, rowNum) -> {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setCreateTime(rs.getTimestamp("create_time"));
        return c;
    };

    public PageBean<Category> findByPage(int page, int pageSize, String keyword) {
        String countSql = "SELECT COUNT(*) FROM category WHERE 1=1";
        String dataSql = "SELECT * FROM category WHERE 1=1";

        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            countSql += " AND (name LIKE ? OR description LIKE ?)";
            dataSql += " AND (name LIKE ? OR description LIKE ?) ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{like, like},
                    dataSql, new Object[]{like, like},
                    CATEGORY_ROW_MAPPER);
        } else {
            dataSql += " ORDER BY id DESC LIMIT ?, ?";
            return super.findPage(page, pageSize,
                    countSql, new Object[]{},
                    dataSql, new Object[]{},
                    CATEGORY_ROW_MAPPER);
        }
    }

    public List<Category> findAll() {
        String sql = "SELECT * FROM category ORDER BY id";
        return super.query(sql, CATEGORY_ROW_MAPPER);
    }

    public Category findById(Integer id) {
        String sql = "SELECT * FROM category WHERE id = ?";
        return super.queryForObject(sql, CATEGORY_ROW_MAPPER, id);
    }

    public void save(Category category) {
        if (category.getId() == null) {
            String sql = "INSERT INTO category (name, description, create_time) VALUES (?, ?, NOW())";
            Number key = super.insertWithGeneratedKey(sql, category.getName(), category.getDescription());
            if (key != null) category.setId(key.intValue());
        } else {
            String sql = "UPDATE category SET name=?, description=? WHERE id=?";
            super.update(sql, category.getName(), category.getDescription(), category.getId());
        }
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        super.update(sql, id);
    }
}