-- ======================================================
-- 操作日志表（AMS.sql 中缺失，补充建表）
-- 字段与 com.dida.dao.OperationLogDao 的 RowMapper / insert 一致
-- ======================================================
CREATE TABLE IF NOT EXISTS operation_log (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  operator VARCHAR(50) COMMENT '操作人',
  operation_type VARCHAR(10) COMMENT '操作类型：I新增 U修改 D删除',
  table_name VARCHAR(50) COMMENT '表名',
  record_id INT COMMENT '记录ID',
  field_name VARCHAR(50) COMMENT '字段名',
  old_value TEXT COMMENT '旧值',
  new_value TEXT COMMENT '新值',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  remark VARCHAR(255) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
