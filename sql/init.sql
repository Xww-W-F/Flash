-- =============================================
-- 闪送校园（FlashCampus）数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS flashcampus DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE flashcampus;

-- =============================================
-- 1. 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_user (
    id BIGINT PRIMARY KEY COMMENT '用户ID',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
    password VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT/RIDER/MERCHANT/ADMIN',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_phone (phone),
    INDEX idx_role (role),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 骑手信息表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_rider (
    id BIGINT PRIMARY KEY COMMENT '骑手ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    real_name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    id_card VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
    student_id VARCHAR(30) DEFAULT NULL COMMENT '学号',
    school_name VARCHAR(100) DEFAULT NULL COMMENT '学校名称',
    audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '骑手状态：0-离线，1-在线，2-配送中',
    current_lat DECIMAL(10,7) DEFAULT NULL COMMENT '当前纬度',
    current_lng DECIMAL(10,7) DEFAULT NULL COMMENT '当前经度',
    rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分',
    total_orders INT NOT NULL DEFAULT 0 COMMENT '总接单数',
    today_orders INT NOT NULL DEFAULT 0 COMMENT '今日接单数',
    total_income DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总收入',
    today_income DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '今日收入',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE INDEX idx_user_id (user_id),
    INDEX idx_audit_status (audit_status),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='骑手信息表';

-- =============================================
-- 3. 商家信息表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_merchant (
    id BIGINT PRIMARY KEY COMMENT '商家ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    shop_name VARCHAR(100) NOT NULL COMMENT '店铺名称',
    shop_address VARCHAR(255) DEFAULT NULL COMMENT '店铺地址',
    lat DECIMAL(10,7) DEFAULT NULL COMMENT '纬度',
    lng DECIMAL(10,7) DEFAULT NULL COMMENT '经度',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    business_hours VARCHAR(50) DEFAULT NULL COMMENT '营业时间',
    business_license VARCHAR(255) DEFAULT NULL COMMENT '营业执照URL',
    food_license VARCHAR(255) DEFAULT NULL COMMENT '食品经营许可证URL',
    audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    rating DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分',
    monthly_sales INT NOT NULL DEFAULT 0 COMMENT '月销量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE INDEX idx_user_id (user_id),
    INDEX idx_audit_status (audit_status),
    INDEX idx_shop_name (shop_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家信息表';

-- =============================================
-- 4. 订单表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_order (
    id BIGINT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(30) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rider_id BIGINT DEFAULT NULL COMMENT '骑手ID',
    delivery_type TINYINT NOT NULL COMMENT '配送类型：1-外卖，2-快递，3-文件，4-物品',
    pickup_address VARCHAR(255) NOT NULL COMMENT '取货地址',
    pickup_lat DECIMAL(10,7) NOT NULL COMMENT '取货纬度',
    pickup_lng DECIMAL(10,7) NOT NULL COMMENT '取货经度',
    pickup_contact VARCHAR(50) DEFAULT NULL COMMENT '取货联系人',
    pickup_phone VARCHAR(20) DEFAULT NULL COMMENT '取货联系电话',
    delivery_address VARCHAR(255) NOT NULL COMMENT '收货地址',
    delivery_lat DECIMAL(10,7) NOT NULL COMMENT '收货纬度',
    delivery_lng DECIMAL(10,7) NOT NULL COMMENT '收货经度',
    delivery_contact VARCHAR(50) DEFAULT NULL COMMENT '收货联系人',
    delivery_phone VARCHAR(20) DEFAULT NULL COMMENT '收货联系电话',
    item_desc VARCHAR(500) DEFAULT NULL COMMENT '物品描述',
    weight DECIMAL(8,2) DEFAULT 0.00 COMMENT '物品重量（kg）',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '配送费',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际支付金额',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付，1-待接单，2-已接单，3-取货中，4-配送中，5-已送达，6-已完成，7-已取消，8-已退款',
    accept_time DATETIME DEFAULT NULL COMMENT '骑手接单时间',
    pickup_time DATETIME DEFAULT NULL COMMENT '取货时间',
    delivery_time DATETIME DEFAULT NULL COMMENT '送达时间',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    cancel_time DATETIME DEFAULT NULL COMMENT '取消时间',
    cancel_reason VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    eta DATETIME DEFAULT NULL COMMENT '预计送达时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_rider_id (rider_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    INDEX idx_delivery_type (delivery_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- =============================================
-- 5. 地址表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_address (
    id BIGINT PRIMARY KEY COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '地址名称',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    lat DECIMAL(10,7) NOT NULL COMMENT '纬度',
    lng DECIMAL(10,7) NOT NULL COMMENT '经度',
    contact VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：0-否，1-是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地址表';

-- =============================================
-- 6. 评价表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_evaluation (
    id BIGINT PRIMARY KEY COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rider_id BIGINT NOT NULL COMMENT '骑手ID',
    rating TINYINT NOT NULL COMMENT '评分：1-5',
    content VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    tags VARCHAR(500) DEFAULT NULL COMMENT '标签（JSON数组）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_rider_id (rider_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- =============================================
-- 7. 支付记录表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_payment (
    id BIGINT PRIMARY KEY COMMENT '支付ID',
    pay_no VARCHAR(30) NOT NULL UNIQUE COMMENT '支付流水号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    pay_method TINYINT NOT NULL DEFAULT 1 COMMENT '支付方式：1-余额，2-微信，3-支付宝',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0-待支付，1-已支付，2-已退款',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    refund_time DATETIME DEFAULT NULL COMMENT '退款时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_pay_no (pay_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- =============================================
-- 8. 钱包表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_wallet (
    id BIGINT PRIMARY KEY COMMENT '钱包ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
    frozen_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    total_income DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '累计收入',
    total_expense DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '累计支出',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='钱包表';

-- =============================================
-- 9. 交易记录表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_transaction (
    id BIGINT PRIMARY KEY COMMENT '交易ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '类型：1-充值，2-消费，3-提现，4-收入，5-退款',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    balance DECIMAL(10,2) NOT NULL COMMENT '交易后余额',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='交易记录表';

-- =============================================
-- 10. 系统配置表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- =============================================
-- 11. 公告表
-- =============================================
CREATE TABLE IF NOT EXISTS fc_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1-系统公告，2-活动公告',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_status (status),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- =============================================
-- 初始数据
-- =============================================

-- 管理员账号（密码：admin123，BCrypt加密）
INSERT INTO fc_user (id, phone, password, nickname, role, status) VALUES
(1, '13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'ADMIN', 1);

-- 系统配置
INSERT INTO fc_config (config_key, config_value, description) VALUES
('base_delivery_fee', '3.00', '基础配送费（元）'),
('base_distance', '2.00', '基础配送距离（公里）'),
('per_km_fee', '1.00', '超出距离单价（元/公里）'),
('free_weight', '5.00', '免重量费阈值（kg）'),
('per_kg_fee', '0.50', '超重单价（元/kg）'),
('peak_fee', '1.00', '高峰时段加价（元）'),
('peak_hours', '11:30-13:00,17:30-19:00', '高峰时段'),
('order_timeout', '300', '订单超时时间（秒）'),
('max_concurrent_orders', '3', '骑手最大同时接单数'),
('order_range_km', '5.00', '接单范围（公里）'),
('platform_commission_rate', '0.15', '平台抽成比例'),
('ai_enabled', 'false', 'AI功能开关'),
('dispatch_mode', 'grab', '派单模式：grab-抢单，assign-派单');

-- 测试学生账号（密码：123456）
INSERT INTO fc_user (id, phone, password, nickname, role, status) VALUES
(2, '13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试学生', 'STUDENT', 1);

-- 测试骑手账号
INSERT INTO fc_user (id, phone, password, nickname, role, status) VALUES
(3, '13800138002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试骑手', 'RIDER', 1);

INSERT INTO fc_rider (id, user_id, real_name, id_card, student_id, school_name, audit_status, status, rating) VALUES
(1, 3, '张三', '110101200001011234', '2020001', '测试大学', 1, 1, 4.80);

-- 测试商家账号
INSERT INTO fc_user (id, phone, password, nickname, role, status) VALUES
(4, '13800138003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试商家', 'MERCHANT', 1);

INSERT INTO fc_merchant (id, user_id, shop_name, shop_address, phone, business_hours, audit_status, rating) VALUES
(1, 4, '校园奶茶店', '测试大学商业街1号', '13800138003', '09:00-22:00', 1, 4.90);

-- 钱包初始化
INSERT INTO fc_wallet (user_id, balance) VALUES
(1, 0.00),
(2, 100.00),
(3, 50.00),
(4, 200.00);

-- 测试地址
INSERT INTO fc_address (id, user_id, name, address, lat, lng, contact, phone, is_default) VALUES
(1, 2, '宿舍', '测试大学3号宿舍楼', 39.9042000, 116.4074000, '张三', '13800138001', 1),
(2, 2, '教学楼', '测试大学主教学楼', 39.9052000, 116.4084000, '张三', '13800138001', 0),
(3, 2, '食堂', '测试大学第一食堂', 39.9032000, 116.4064000, '张三', '13800138001', 0);
