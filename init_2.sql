-- ============================================================
-- 购物商城系统 数据库初始化脚本
-- 数据库名称: shopping_management
-- 基于项目实体类和 Mapper 逆向生成
-- ============================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `shopping_management`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `shopping_management`;

-- ============================================================
-- 1. 用户表 (users)
-- ============================================================
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
    `id`           INT          NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    `username`     VARCHAR(50)  NOT NULL                 COMMENT '用户名',
    `password`     VARCHAR(255) NOT NULL                 COMMENT '密码（明文存储，项目未使用加密）',
    `email`        VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
    `phone`        VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    `role`         VARCHAR(20)  NOT NULL DEFAULT 'USER'  COMMENT '角色: ADMIN / USER',
    `status`       TINYINT(1)   NOT NULL DEFAULT 1       COMMENT '状态: 1=启用, 0=禁用',
    `created_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 2. 商品表 (product)
-- ============================================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id`           INT            NOT NULL AUTO_INCREMENT  COMMENT '商品ID',
    `name`         VARCHAR(200)   NOT NULL                 COMMENT '商品名称',
    `price`        DECIMAL(10,2)  NOT NULL DEFAULT 0.00    COMMENT '商品价格',
    `stock`        INT            NOT NULL DEFAULT 0       COMMENT '库存数量',
    `image`        VARCHAR(500)   DEFAULT NULL             COMMENT '商品图片URL',
    `status`       TINYINT(1)     NOT NULL DEFAULT 1       COMMENT '状态: 1=上架, 0=下架',
    `created_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ============================================================
-- 3. 购物车表 (cart)
-- ============================================================
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
    `id`           INT      NOT NULL AUTO_INCREMENT  COMMENT '购物车项ID',
    `user_id`      INT      NOT NULL                 COMMENT '用户ID',
    `product_id`   INT      NOT NULL                 COMMENT '商品ID',
    `quantity`     INT      NOT NULL DEFAULT 1       COMMENT '数量',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_cart_user`    FOREIGN KEY (`user_id`)    REFERENCES `users`   (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ============================================================
-- 4. 订单表 (orders)
--    注意：表名 orders，不是 order（因为 order 是 MySQL 保留字）
-- ============================================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '订单ID',
    `order_no`     VARCHAR(50)    NOT NULL                 COMMENT '订单号',
    `user_id`      INT            NOT NULL                 COMMENT '用户ID',
    `total_amount` DECIMAL(10,2)  NOT NULL DEFAULT 0.00    COMMENT '订单总金额',
    `status`       INT            NOT NULL DEFAULT 0       COMMENT '状态: 0=待支付, 1=已支付, 2=已发货, 3=已完成, 4=已取消',
    `created_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_time` (`created_time`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ============================================================
-- 5. 订单项表 (order_items)
-- ============================================================
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '订单项ID',
    `order_id`      BIGINT         NOT NULL                 COMMENT '订单ID',
    `product_id`    INT            NOT NULL                 COMMENT '商品ID',
    `product_name`  VARCHAR(200)   NOT NULL                 COMMENT '商品名称（快照）',
    `product_price` DECIMAL(10,2)  NOT NULL                 COMMENT '商品单价（快照）',
    `quantity`      INT            NOT NULL DEFAULT 1       COMMENT '购买数量',
    `created_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`),
    CONSTRAINT `fk_order_item_order`   FOREIGN KEY (`order_id`)   REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_order_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单项表';


-- ============================================================
-- 初始化数据
-- ============================================================

-- ----------------------------
-- 管理员账号
-- 密码: admin123
-- ----------------------------
INSERT INTO `users` (`username`, `password`, `email`, `phone`, `role`, `status`) VALUES
('admin',    'admin123',    'admin@shop.com',    '13800000001', 'ADMIN', 1);

-- ----------------------------
-- 普通测试用户
-- 密码: 123456
-- ----------------------------
INSERT INTO `users` (`username`, `password`, `email`, `phone`, `role`, `status`) VALUES
('zhangsan', '123456', 'zhangsan@example.com', '13800000002', 'USER', 1),
('lisi',     '123456', 'lisi@example.com',     '13800000003', 'USER', 1),
('wangwu',   '123456', 'wangwu@example.com',   '13800000004', 'USER', 1);

-- ----------------------------
-- 测试商品
-- ----------------------------
INSERT INTO `product` (`name`, `price`, `stock`, `image`, `status`) VALUES
('华为 Mate 60 Pro',       6999.00, 100, 'https://picsum.photos/seed/p1/400/400', 1),
('iPhone 15 Pro Max',      9999.00,  80, 'https://picsum.photos/seed/p2/400/400', 1),
('MacBook Air M3',        8999.00,  50, 'https://picsum.photos/seed/p3/400/400', 1),
('AirPods Pro 2',         1899.00, 200, 'https://picsum.photos/seed/p4/400/400', 1),
('小米 14 Ultra',          5999.00, 120, 'https://picsum.photos/seed/p5/400/400', 1),
('戴尔 XPS 15 笔记本',     12999.00, 30, 'https://picsum.photos/seed/p6/400/400', 1),
('机械革命 旷世 16 游戏本',  7999.00,  60, 'https://picsum.photos/seed/p7/400/400', 1),
('iPad Pro M4',            8499.00,  90, 'https://picsum.photos/seed/p8/400/400', 1),
('索尼 WH-1000XM5 耳机',   2499.00, 150, 'https://picsum.photos/seed/p9/400/400', 1),
('罗技 G Pro X 键盘',      1299.00, 180, 'https://picsum.photos/seed/p10/400/400', 1);

-- ----------------------------
-- 测试购物车数据（zhangsan 的购物车）
-- ----------------------------
INSERT INTO `cart` (`user_id`, `product_id`, `quantity`) VALUES
(2, 1, 1),   -- 华为 Mate 60 Pro
(2, 3, 1),   -- MacBook Air M3
(2, 4, 2);   -- AirPods Pro 2 x2

-- ----------------------------
-- 测试订单（zhangsan 的订单）
-- 订单号格式: ORD + yyyyMMdd + 6位序列
-- ----------------------------
INSERT INTO `orders` (`order_no`, `user_id`, `total_amount`, `status`, `created_time`) VALUES
('ORD20250101000001', 2, 16998.00, 3, '2025-01-01 10:30:00'),  -- 已完成
('ORD20250115000002', 2, 1899.00,  1, '2025-01-15 14:20:00'),  -- 已支付
('ORD20250201000003', 2, 6999.00,  0, '2025-02-01 09:00:00');  -- 待支付

-- 订单项
INSERT INTO `order_items` (`order_id`, `product_id`, `product_name`, `product_price`, `quantity`) VALUES
(1, 1, '华为 Mate 60 Pro',   6999.00, 1),
(1, 3, 'MacBook Air M3',    8999.00, 1),
(2, 4, 'AirPods Pro 2',     1899.00, 1),
(3, 1, '华为 Mate 60 Pro',   6999.00, 1);
