package com.dida.dao;

import com.dida.pojo.PageBean;
import com.dida.utils.JdbcTemplateHolder;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

public abstract class BaseDao<T> {

    protected JdbcTemplate getJdbcTemplate() {
        return JdbcTemplateHolder.getJdbcTemplate();
    }

    /**
     * 通用分页查询模板
     */
    protected PageBean<T> findPage(int pageNum, int pageSize,
                                   String countSql, Object[] countParams,
                                   String dataSql, Object[] dataParams,
                                   RowMapper<T> rowMapper) {
        JdbcTemplate jt = getJdbcTemplate();

        Long totalCount = jt.queryForObject(countSql, Long.class, countParams);
        if (totalCount == null) totalCount = 0L;

        int start = (pageNum - 1) * pageSize;
        Object[] extendedParams = new Object[dataParams.length + 2];
        System.arraycopy(dataParams, 0, extendedParams, 0, dataParams.length);
        extendedParams[dataParams.length] = start;
        extendedParams[dataParams.length + 1] = pageSize;

        List<T> list = jt.query(dataSql, rowMapper, extendedParams);
        return new PageBean<>(pageNum, pageSize, totalCount.intValue(), list);
    }

    /**
     * 通用插入方法（返回自增主键）
     */
    protected Number insertWithGeneratedKey(String sql, Object... args) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keyHolder);
        return keyHolder.getKey();
    }

    /**
     * 通用更新方法
     */
    protected int update(String sql, Object... args) {
        return getJdbcTemplate().update(sql, args);
    }

    /**
     * 通用查询单条记录
     */
    protected T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) {
        try {
            return getJdbcTemplate().queryForObject(sql, rowMapper, args);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * 通用查询列表
     */
    protected List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
        return getJdbcTemplate().query(sql, rowMapper, args);
    }
}