-- ======================================================
-- 1. 分类表（基础档案模块）
-- ======================================================
CREATE TABLE category (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description VARCHAR(200) COMMENT '分类描述',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- -- ======================================================
-- -- 2. 用户表（用户登录模块）
-- -- ======================================================
-- CREATE TABLE user (
--   id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
--   user_name VARCHAR(30) UNIQUE NOT NULL COMMENT '登录用户名',
--   password VARCHAR(64) NOT NULL COMMENT '登录密码（MD5加密）',
--   real_name VARCHAR(20) COMMENT '真实姓名',
--   access TINYINT DEFAULT 2 COMMENT '权限级别：1管理员 2普通用户',
--   create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
-- );

-- ======================================================
-- 3. 供应商表（独立基础档案模块，无外键依赖）
-- ======================================================
CREATE TABLE supplier (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  name VARCHAR(80) NOT NULL COMMENT '供应商名称',
  contact VARCHAR(20) COMMENT '联系人',
  phone VARCHAR(15) COMMENT '联系电话',
  address VARCHAR(200) COMMENT '公司地址（修正原adress拼写）',
  status TINYINT DEFAULT 1 COMMENT '状态：1合作中 0已停用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- ======================================================
-- 4. 资产表（核心资产档案模块，融合到期预警字段）
-- ======================================================
CREATE TABLE asset (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  code VARCHAR(30) UNIQUE NOT NULL COMMENT '资产唯一编码（新增，企业必备）',
  name VARCHAR(100) NOT NULL COMMENT '资产名称',
  category_id INT NOT NULL COMMENT '外键：分类ID',
  supplier_id INT COMMENT '外键：供应商ID（可为空）',
  current_quantity INT DEFAULT 0 COMMENT '当前在库数量',
  safety_quantity INT DEFAULT 5 COMMENT '安全库存阈值（库存预警用）',
  purchase_date DATE COMMENT '购入日期（到期预警用，替代原safety_time）',
  warranty_months INT DEFAULT 12 COMMENT '质保月数（到期预警用，替代原safety_time）',
  status TINYINT DEFAULT 1 COMMENT '状态：1在库 2已领用 3维修中 4已报废',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (category_id) REFERENCES category(id),
  FOREIGN KEY (supplier_id) REFERENCES supplier(id)
);

-- ======================================================
-- 5. 领用归还模块（主表 + 明细表）
-- ======================================================
-- 5.1 领用归还主表（新增状态和预计归还日期）
CREATE TABLE requisition_registration (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  requisition_no VARCHAR(30) UNIQUE NOT NULL COMMENT '单号（如：LY20260712001）',
  recipient VARCHAR(20) NOT NULL COMMENT '领用人姓名',
  phone VARCHAR(15) COMMENT '领用人电话',
  total_quantity INT DEFAULT 0 COMMENT '领用总数量（冗余统计）',
  expected_return_time DATE COMMENT '预计归还日期',
  actual_return_time DATETIME COMMENT '实际归还时间（NULL表示未归还）',
  status TINYINT DEFAULT 0 COMMENT '状态：0使用中 1已归还（新增）',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
);

-- 5.2 领用归还明细表（修正外键字段名和拼写）
CREATE TABLE requisition_registration_details (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  requisition_registration_id INT NOT NULL COMMENT '外键：关联领用主表ID（修正原拼写）',
  asset_id INT NOT NULL COMMENT '外键：关联资产ID',
  quantity INT DEFAULT 1 COMMENT '领用数量（原total_quantity重命名）',
  unit VARCHAR(10) COMMENT '单位（如：台、个、套）',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (requisition_registration_id) REFERENCES requisition_registration(id) ON DELETE CASCADE,
  FOREIGN KEY (asset_id) REFERENCES asset(id)
);

-- ======================================================
-- 6. 维修模块（主表 + 明细表）
-- ======================================================
-- 6.1 维修主表（新增状态和总金额）
CREATE TABLE maintenance_order (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  maintenance_order_no VARCHAR(30) UNIQUE NOT NULL COMMENT '维修单号（如：WX20260712001）',
  repair_technician VARCHAR(20) COMMENT '维修技师姓名',
  phone VARCHAR(15) COMMENT '技师联系电话',
  repair_duration DECIMAL(5,1) COMMENT '总维修工时（小时）',
  total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '维修总费用（新增）',
  status TINYINT DEFAULT 1 COMMENT '状态：1待维修 2维修中 3已完成（新增）',
  remark VARCHAR(200) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
);

-- 6.2 维修明细表（细化字段，支持费用和内容）
CREATE TABLE maintenance_order_details (
  id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  maintenance_order_id INT NOT NULL COMMENT '外键：关联维修主表ID',
  asset_id INT NOT NULL COMMENT '外键：关联资产ID',
  repair_content VARCHAR(200) COMMENT '具体维修内容描述',
  quantity INT DEFAULT 1 COMMENT '维修数量（原total_quantity重命名）',
  unit VARCHAR(10) COMMENT '单位',
  repair_duration DECIMAL(5,1) COMMENT '单项维修工时',
  cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '单项维修费用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (maintenance_order_id) REFERENCES maintenance_order(id) ON DELETE CASCADE,
  FOREIGN KEY (asset_id) REFERENCES asset(id)
);

-- ======================================================
-- 7. 预警模块实现说明（无需额外建表，使用查询SQL）
-- ======================================================
-- 7.1 库存预警（资产当前库存低于安全库存阈值）
-- SELECT * FROM asset WHERE current_quantity < safety_quantity AND status != 4;
-- 在JSP页面循环时，对符合条件的数据行动态添加 class="table-danger" 标红，
-- 补货建议量计算：safety_quantity * 2 - current_quantity

-- 7.2 到期预警（购入日期 + 质保月数 小于 当前日期）
-- SELECT * FROM asset 
-- WHERE DATE_ADD(purchase_date, INTERVAL warranty_months MONTH) < CURDATE() 
-- AND status != 4;

-- 7.3 仪表盘统计卡片（直接在Controller中查询，封装到Map转发给JSP）
-- 总资产数：SELECT COUNT(*) FROM asset WHERE status != 4
-- 库存预警数：SELECT COUNT(*) FROM asset WHERE current_quantity < safety_quantity
-- 待归还数：SELECT COUNT(*) FROM requisition_registration WHERE status = 0
-- 维修中数：SELECT COUNT(*) FROM maintenance_order WHERE status = 2



-- ======================================================
-- 企业轻量资产管理系统 - 初始化数据插入脚本
-- 说明：包含分类、用户、供应商、资产、领用、维修等完整演示数据
-- 所有外键关系已校验，数据符合业务逻辑和预警条件
-- ======================================================

-- ----------------------------
-- 1. 分类数据 (category)
-- ----------------------------
INSERT INTO category (id, name, description, create_time) VALUES
(1, '办公设备', '打印机、复印机、扫描仪等办公用设备', '2026-01-10 10:00:00'),
(2, 'IT设备', '电脑、服务器、网络设备、显示器等', '2026-01-12 10:00:00'),
(3, '办公家具', '桌椅、文件柜、沙发等办公家具', '2026-01-15 10:00:00'),
(4, '实验仪器', '实验室专用仪器设备', '2026-02-01 10:00:00'),
(5, '交通工具', '汽车、电动车、自行车等', '2026-02-10 10:00:00'),
(6, '通讯设备', '手机、对讲机、电话机等', '2026-03-01 10:00:00'),
(7, '生活电器', '空调、冰箱、微波炉等生活电器', '2026-03-15 10:00:00');

-- ----------------------------
-- 2. 用户数据 (user)  密码均为 123456 的 MD5 值
-- ----------------------------
-- 旧 user 表已废弃（改用 sys_user + RBAC，见文件末尾 sys_user 初始化数据）
-- INSERT INTO user (id, user_name, password, real_name, access, create_time) VALUES
-- (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, '2026-01-01 08:00:00'),
-- (2, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 2, '2026-01-05 08:00:00'),
-- (3, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 2, '2026-01-10 08:00:00');

-- ----------------------------
-- 3. 供应商数据 (supplier)
-- ----------------------------
INSERT INTO supplier (id, name, contact, phone, address, status, create_time) VALUES
(1, '联想科技集团', '王经理', '13800138001', '北京市海淀区联想大厦', 1, '2026-01-15 09:00:00'),
(2, '惠普中国有限公司', '李主管', '13900139002', '上海市浦东新区惠普总部', 1, '2026-01-20 09:00:00'),
(3, '华为技术有限公司', '张经理', '13700137003', '深圳市南山区华为基地', 1, '2026-02-01 09:00:00'),
(4, '小米科技有限责任公司', '赵店长', '13600136004', '北京市朝阳区小米科技园', 1, '2026-02-15 09:00:00'),
(5, '戴尔中国有限公司', '刘经理', '13500135005', '厦门市戴尔工厂', 1, '2026-03-01 09:00:00'),
(6, '得力办公用品', '陈主管', '13400134006', '上海市浦东新区得力总部', 1, '2026-03-10 09:00:00'),
(7, '格力电器', '孙经理', '13300133007', '珠海市格力工业园', 1, '2026-03-20 09:00:00'),
(8, '西门子中国', '周经理', '13200132008', '北京市朝阳区西门子大厦', 1, '2026-04-01 09:00:00');

-- ----------------------------
-- 4. 资产数据 (asset)
-- 说明：包含库存预警（current_quantity < safety_quantity）和到期预警（质保到期 < 当前日期）的数据
-- 当前日期假设为 2026-07-12，部分购入日期较早以使质保到期
-- ----------------------------
INSERT INTO asset (id, code, name, category_id, supplier_id, current_quantity, safety_quantity, purchase_date, warranty_months, status, create_time) VALUES
(1, 'ZC-2026-0001', '联想ThinkPad X1 Carbon Gen11 笔记本', 2, 1, 8, 5, '2025-12-10', 24, 1, '2026-01-15 10:00:00'),
(2, 'ZC-2026-0002', '惠普 LaserJet MFP M428fdw 激光打印机', 1, 2, 3, 5, '2026-01-05', 12, 1, '2026-01-20 10:00:00'),
(3, 'ZC-2026-0003', '华为 MatePad Pro 13.2 平板电脑', 6, 3, 12, 8, '2026-02-01', 12, 1, '2026-02-05 10:00:00'),
(4, 'ZC-2026-0004', '小米空气净化器 4 Pro', 7, 4, 6, 6, '2025-11-15', 12, 1, '2026-02-10 10:00:00'),
(5, 'ZC-2026-0005', '戴尔 PowerEdge T150 服务器', 2, 5, 2, 3, '2025-09-20', 36, 1, '2026-02-20 10:00:00'),
(6, 'ZC-2026-0006', '得力 钢制文件柜 1850型', 3, 6, 15, 10, '2026-01-20', 12, 1, '2026-03-01 10:00:00'),
(7, 'ZC-2026-0007', '格力 1.5匹 变频空调 KFR-35GW', 7, 7, 4, 5, '2025-06-15', 36, 1, '2026-03-10 10:00:00'),
(8, 'ZC-2026-0008', '西门子 PLC S7-1200 控制器', 4, 8, 10, 8, '2025-12-01', 18, 1, '2026-03-15 10:00:00'),
(9, 'ZC-2026-0009', '华为 S5735S 交换机 48口', 2, 3, 5, 4, '2025-10-10', 24, 1, '2026-03-20 10:00:00'),
(10, 'ZC-2026-0010', '联想 23.8英寸 显示器 L24q', 2, 1, 20, 15, '2026-02-20', 12, 1, '2026-04-01 10:00:00'),
(11, 'ZC-2026-0011', '惠普 笔记本 ProBook 440 G10', 2, 2, 1, 5, '2025-08-05', 24, 2, '2026-04-10 10:00:00'),   -- 已领用
(12, 'ZC-2026-0012', '小米 智能门锁 Pro', 7, 4, 7, 5, '2026-01-10', 12, 3, '2026-04-15 10:00:00'),   -- 维修中
(13, 'ZC-2026-0013', '戴尔 27英寸 显示器 P2723D', 2, 5, 9, 6, '2025-07-20', 24, 1, '2026-04-20 10:00:00'),
(14, 'ZC-2026-0014', '得力 办公椅 人体工学款', 3, 6, 18, 10, '2026-02-15', 12, 1, '2026-05-01 10:00:00'),
(15, 'ZC-2026-0015', '格力 3匹 柜式空调 KFR-72LW', 7, 7, 2, 3, '2025-05-20', 36, 1, '2026-05-10 10:00:00'),
(16, 'ZC-2026-0016', '联想 昭阳 K4 笔记本', 2, 1, 0, 5, '2024-12-01', 24, 4, '2026-05-15 10:00:00');   -- 已报废

-- ----------------------------
-- 5. 领用归还主表 (requisition_registration)
-- 包含使用中（status=0）和已归还（status=1）的单据
-- ----------------------------
INSERT INTO requisition_registration (id, requisition_no, recipient, phone, total_quantity, expected_return_time, actual_return_time, status, create_time, update_time) VALUES
(1, 'LY20260712001', '张伟', '13812345678', 3, '2026-07-20', NULL, 0, '2026-07-12 09:00:00', '2026-07-12 09:00:00'),
(2, 'LY20260713002', '李娜', '13987654321', 5, '2026-07-25', NULL, 0, '2026-07-13 14:30:00', '2026-07-13 14:30:00'),
(3, 'LY20260714003', '王强', '13711223344', 2, '2026-07-18', '2026-07-17 16:00:00', 1, '2026-07-14 10:15:00', '2026-07-17 16:00:00'),
(4, 'LY20260715004', '赵敏', '13699887766', 4, '2026-07-28', NULL, 0, '2026-07-15 08:45:00', '2026-07-15 08:45:00'),
(5, 'LY20260716005', '刘洋', '13555667788', 6, '2026-07-30', NULL, 0, '2026-07-16 11:20:00', '2026-07-16 11:20:00');

-- ----------------------------
-- 6. 领用归还明细表 (requisition_registration_details)
-- 每条明细关联的资产必须存在且库存数量足够（领用时业务已校验）
-- 注意：由于领用会减少库存，初始数据中 asset.current_quantity 已考虑这些领用量
-- ----------------------------
INSERT INTO requisition_registration_details (id, requisition_registration_id, asset_id, quantity, unit, create_time) VALUES
(1, 1, 1, 1, '台', '2026-07-12 09:00:00'),
(2, 1, 3, 2, '台', '2026-07-12 09:00:00'),
(3, 2, 2, 1, '台', '2026-07-13 14:30:00'),
(4, 2, 5, 2, '台', '2026-07-13 14:30:00'),
(5, 2, 9, 2, '台', '2026-07-13 14:30:00'),
(6, 3, 4, 1, '台', '2026-07-14 10:15:00'),
(7, 3, 7, 1, '台', '2026-07-14 10:15:00'),
(8, 4, 8, 2, '个', '2026-07-15 08:45:00'),
(9, 4, 10, 2, '台', '2026-07-15 08:45:00'),
(10, 5, 6, 3, '个', '2026-07-16 11:20:00'),
(11, 5, 12, 3, '个', '2026-07-16 11:20:00');

-- ----------------------------
-- 7. 维修主表 (maintenance_order)
-- 状态：1待维修、2维修中、3已完成
-- ----------------------------
INSERT INTO maintenance_order (id, maintenance_order_no, repair_technician, phone, repair_duration, total_amount, status, remark, create_time, update_time) VALUES
(1, 'WX20260712001', '陈师傅', '13811223344', 2.5, 450.00, 2, '打印机卡纸，需更换搓纸轮', '2026-07-12 10:00:00', '2026-07-12 10:00:00'),
(2, 'WX20260713002', '刘工', '13955667788', 1.0, 120.00, 1, '空调不制冷，检查冷媒', '2026-07-13 15:30:00', '2026-07-13 15:30:00'),
(3, 'WX20260714003', '王师傅', '13799887766', 3.0, 680.00, 3, '服务器硬盘故障，更换硬盘并恢复数据', '2026-07-14 09:20:00', '2026-07-15 18:00:00'),
(4, 'WX20260715004', '李工', '13611223355', 0.5, 80.00, 1, '鼠标双击问题，更换微动开关', '2026-07-15 11:00:00', '2026-07-15 11:00:00'),
(5, 'WX20260716005', '张技师', '13555667799', 2.0, 320.00, 2, '交换机端口故障，更换模块', '2026-07-16 08:30:00', '2026-07-16 08:30:00');

-- ----------------------------
-- 8. 维修明细表 (maintenance_order_details)
-- 关联资产必须存在，且状态符合业务（在库或已领用方可维修）
-- ----------------------------
INSERT INTO maintenance_order_details (id, maintenance_order_id, asset_id, repair_content, quantity, unit, repair_duration, cost, create_time) VALUES
(1, 1, 2, '更换搓纸轮', 1, '个', 1.5, 280.00, '2026-07-12 10:00:00'),
(2, 1, 2, '清洁内部传感器', 1, '次', 1.0, 170.00, '2026-07-12 10:00:00'),
(3, 2, 7, '加注冷媒', 1, '次', 0.5, 80.00, '2026-07-13 15:30:00'),
(4, 2, 7, '清洗过滤网', 1, '次', 0.5, 40.00, '2026-07-13 15:30:00'),
(5, 3, 5, '更换硬盘（2块）', 2, '块', 1.5, 460.00, '2026-07-14 09:20:00'),
(6, 3, 5, '数据恢复服务', 1, '次', 1.5, 220.00, '2026-07-14 09:20:00'),
(7, 4, 11, '更换微动开关', 1, '个', 0.5, 80.00, '2026-07-15 11:00:00'),
(8, 5, 9, '更换SFP模块（2个）', 2, '个', 1.0, 240.00, '2026-07-16 08:30:00'),
(9, 5, 9, '更新固件', 1, '次', 1.0, 80.00, '2026-07-16 08:30:00');

-- ----------------------------
-- 9. 数据验证查询（可选，用于检查外键一致性）
-- 以下查询可帮助验证插入数据的完整性，执行后不应返回空结果
-- ----------------------------
-- 检查每个资产是否都有对应的分类和供应商（供应商允许为空）
-- SELECT a.id, a.name, c.id AS category_id, s.id AS supplier_id
-- FROM asset a
-- LEFT JOIN category c ON a.category_id = c.id
-- LEFT JOIN supplier s ON a.supplier_id = s.id
-- WHERE c.id IS NULL OR (a.supplier_id IS NOT NULL AND s.id IS NULL);

-- 检查领用明细中的资产是否存在且库存不为负
-- SELECT d.id, d.asset_id, a.current_quantity, d.quantity
-- FROM requisition_registration_details d
-- JOIN asset a ON d.asset_id = a.id
-- WHERE a.current_quantity < d.quantity;  -- 理论上不应有数据

-- 检查维修明细中的资产是否存在
-- SELECT d.id, d.asset_id, a.id
-- FROM maintenance_order_details d
-- LEFT JOIN asset a ON d.asset_id = a.id
-- WHERE a.id IS NULL;

-- 查看库存预警资产（当前库存低于安全库存）
-- SELECT * FROM asset WHERE current_quantity < safety_quantity AND status != 4;

-- 查看到期预警资产（质保到期日 < 当前日期 2026-07-12）
-- SELECT *, DATE_ADD(purchase_date, INTERVAL warranty_months MONTH) AS expiry_date
-- FROM asset
-- WHERE DATE_ADD(purchase_date, INTERVAL warranty_months MONTH) < CURDATE() AND status != 4;


-- ==========================================
-- 1. 建表（已存在则先删除，谨慎操作）
-- ==========================================
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_name VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,          -- 生产环境务必存储BCrypt密文
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_role (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(100),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    permission_str VARCHAR(100) NOT NULL UNIQUE,
    permission_name VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sys_user_role (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
);

CREATE TABLE sys_role_permission (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id),
    FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
);

-- ==========================================
-- 2. 插入权限数据（来自你的URL_PERM_MAPPINGS）
-- ==========================================
INSERT INTO sys_permission (id, permission_str, permission_name) VALUES
(1,  'dashboard:view',        '查看仪表盘'),
(2,  'asset:list',            '查看资产列表'),
(3,  'asset:add',             '新增资产'),
(4,  'asset:edit',            '编辑资产'),
(5,  'asset:delete',          '删除资产'),
(6,  'supplier:list',         '查看供应商列表'),
(7,  'supplier:add',          '新增供应商'),
(8,  'supplier:delete',       '删除供应商'),
(9,  'category:list',         '查看分类列表'),
(10, 'category:add',          '新增分类'),
(11, 'category:delete',       '删除分类'),
(12, 'requisition:list',      '查看领用单列表'),
(13, 'requisition:add',       '新建领用单'),
(14, 'requisition:edit',      '编辑领用单'),
(15, 'requisition:delete',    '删除领用单'),
(16, 'maintenance:list',      '查看维修单列表'),
(17, 'maintenance:add',       '新建维修单'),
(18, 'maintenance:edit',      '编辑维修单'),
(19, 'maintenance:delete',    '删除维修单'),
(20, 'stock:view',            '查看库存预警'),
(21, 'expiry:view',           '查看到期预警');

-- ==========================================
-- 3. 创建角色
-- ==========================================
INSERT INTO sys_role (id, role_name, description) VALUES
(1, 'super_admin',           '超级管理员，拥有全部权限'),
(2, 'asset_admin',           '资产管理员，管理资产、供应商、分类、预警'),
(3, 'maintenance_engineer',  '维修工程师，处理维修单及查看资产'),
(4, 'user',                  '普通员工，查看仪表盘、资产列表，操作领用单和维修单');

-- ==========================================
-- 4. 分配权限给角色
-- ==========================================
-- 超级管理员：所有权限（id 1~21）
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21);

-- 资产管理员：仪表盘、资产CRUD、供应商CRU、分类CRU、预警
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2,1),  -- dashboard:view
(2,2),(2,3),(2,4),(2,5),  -- asset:*
(2,6),(2,7),(2,8),        -- supplier:*
(2,9),(2,10),(2,11),      -- category:*
(2,20),(2,21);            -- stock:view, expiry:view

-- 维修工程师：仪表盘、查看资产、维修单CRUD
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3,1),  -- dashboard:view
(3,2),  -- asset:list
(3,16),(3,17),(3,18),(3,19); -- maintenance:*

-- 普通员工：仪表盘、资产列表、领用单CRUD、维修单CRUD、预警
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(4,1),  -- dashboard:view
(4,2),  -- asset:list
(4,12),(4,13),(4,14),(4,15), -- requisition:*
(4,16),(4,17),(4,18),(4,19), -- maintenance:*
(4,20),(4,21);               -- stock:view, expiry:view

-- ==========================================
-- 5. 创建用户并分配角色（演示用，密码用 MD5 加密存储）
-- ==========================================
INSERT INTO sys_user (id, user_name, password) VALUES
(1, 'admin',            MD5('123456')),     -- 超级管理员
(2, 'asset_mgr',        MD5('asset123')),   -- 资产管理员
(3, 'maintainer',       MD5('repair123')),  -- 维修工程师
(4, 'normal_user',      MD5('user123'));    -- 普通员工


INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),   -- admin → super_admin
(2, 2),   -- asset_mgr → asset_admin
(3, 3),   -- maintainer → maintenance_engineer
(4, 4);   -- normal_user → user

-- ==========================================
-- 为 asset 表增加 extra JSON 字段
-- ==========================================
ALTER TABLE asset ADD COLUMN extra JSON NULL COMMENT '动态扩展属性（JSON格式）' AFTER status;