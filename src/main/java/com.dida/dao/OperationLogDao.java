package com.dida.dao;

import com.dida.pojo.OperationLog;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;

public class OperationLogDao extends BaseDao<OperationLog> {

    private static final RowMapper<OperationLog> LOG_ROW_MAPPER = (rs, rowNum) -> {
        OperationLog log = new OperationLog();
        log.setId(rs.getInt("id"));
        log.setOperator(rs.getString("operator"));
        log.setOperationType(rs.getString("operation_type"));
        log.setTableName(rs.getString("table_name"));
        log.setRecordId(rs.getInt("record_id"));
        log.setFieldName(rs.getString("field_name"));
        log.setOldValue(rs.getString("old_value"));
        log.setNewValue(rs.getString("new_value"));
        log.setCreateTime(rs.getTimestamp("create_time"));
        log.setRemark(rs.getString("remark"));
        return log;
    };

    public void insert(OperationLog log) {
        String sql = "INSERT INTO operation_log (operator, operation_type, table_name, record_id, field_name, old_value, new_value, remark) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        super.update(sql,
                log.getOperator(),
                log.getOperationType(),
                log.getTableName(),
                log.getRecordId(),
                log.getFieldName(),
                log.getOldValue(),
                log.getNewValue(),
                log.getRemark()
        );
    }

    public List<OperationLog> findByTableAndRecordId(String tableName, Integer recordId) {
        String sql = "SELECT * FROM operation_log WHERE table_name = ? AND record_id = ? ORDER BY create_time DESC";
        return super.query(sql, LOG_ROW_MAPPER, tableName, recordId);
    }
}