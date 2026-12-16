-- ============================================================
-- 友喵·宠物护理商城 数据库初始化脚本
-- 数据库：pet_shop（独立于原 sky_take_out，可直接重复执行重建）
-- 用法：mysql -uroot -p < db/pet_mall.sql
-- ============================================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS `pet_shop` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `pet_shop`;

DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `consignee` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '收货人',
  `sex` varchar(2) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '性别',
  `phone` varchar(11) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '手机号',
  `province_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '省级区划编号',
  `province_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '省级名称',
  `city_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '市级区划编号',
  `city_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '市级名称',
  `district_code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '区级区划编号',
  `district_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '区级名称',
  `detail` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '详细地址',
  `label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '标签',
  `is_default` tinyint(1) NOT NULL DEFAULT '0' COMMENT '默认 0 否 1是',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='地址簿';
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type` int DEFAULT NULL COMMENT '类型   1 商品分类 2 套餐分类',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '顺序',
  `status` int DEFAULT NULL COMMENT '分类状态 0:禁用，1:启用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='商品及护理套餐分类';
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '商品名称',
  `category_id` bigint NOT NULL COMMENT '商品分类id',
  `price` decimal(10,2) DEFAULT NULL COMMENT '商品价格',
  `image` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '图片',
  `description` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '描述信息',
  `status` int DEFAULT '1' COMMENT '0 停售 1 起售',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_dish_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='商品';
DROP TABLE IF EXISTS `dish_flavor`;
CREATE TABLE `dish_flavor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dish_id` bigint NOT NULL COMMENT '商品',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '规格名称',
  `value` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '规格数据list',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='商品规格关系表';
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '姓名',
  `username` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '用户名',
  `password` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '密码',
  `phone` varchar(11) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '手机号',
  `sex` varchar(2) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '性别',
  `id_number` varchar(18) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '身份证号',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:启用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='员工信息';
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '名字',
  `image` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '图片',
  `order_id` bigint NOT NULL COMMENT '订单id',
  `dish_id` bigint DEFAULT NULL COMMENT '商品id',
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_flavor` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '规格',
  `number` int NOT NULL DEFAULT '1' COMMENT '数量',
  `amount` decimal(10,2) NOT NULL COMMENT '金额',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='订单明细表';
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `number` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '订单号',
  `status` int NOT NULL DEFAULT '1' COMMENT '订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消 7退款',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `address_book_id` bigint NOT NULL COMMENT '地址id',
  `order_time` datetime NOT NULL COMMENT '下单时间',
  `checkout_time` datetime DEFAULT NULL COMMENT '结账时间',
  `pay_method` int NOT NULL DEFAULT '1' COMMENT '支付方式 1微信,2支付宝',
  `pay_status` tinyint NOT NULL DEFAULT '0' COMMENT '支付状态 0未支付 1已支付 2退款',
  `amount` decimal(10,2) NOT NULL COMMENT '实收金额',
  `remark` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '备注',
  `phone` varchar(11) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '手机号',
  `address` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '地址',
  `user_name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '用户名称',
  `consignee` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '收货人',
  `cancel_reason` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '订单取消原因',
  `rejection_reason` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '订单拒绝原因',
  `cancel_time` datetime DEFAULT NULL COMMENT '订单取消时间',
  `estimated_delivery_time` datetime DEFAULT NULL COMMENT '预计送达时间',
  `delivery_status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '配送状态  1立即送出  0选择具体时间',
  `delivery_time` datetime DEFAULT NULL COMMENT '送达时间',
  `pack_amount` int DEFAULT NULL COMMENT '打包费',
  `tableware_number` int DEFAULT NULL COMMENT '餐具数量',
  `tableware_status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '餐具数量状态  1按餐量提供  0选择具体数量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='订单表';
DROP TABLE IF EXISTS `setmeal`;
CREATE TABLE `setmeal` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_id` bigint NOT NULL COMMENT '商品分类id',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '套餐名称',
  `price` decimal(10,2) NOT NULL COMMENT '套餐价格',
  `status` int DEFAULT '1' COMMENT '售卖状态 0:停售 1:起售',
  `description` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '描述信息',
  `image` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '图片',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_setmeal_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='套餐';
DROP TABLE IF EXISTS `setmeal_dish`;
CREATE TABLE `setmeal_dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_id` bigint DEFAULT NULL COMMENT '商品id',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '商品名称 （冗余字段）',
  `price` decimal(10,2) DEFAULT NULL COMMENT '商品单价（冗余字段）',
  `copies` int DEFAULT NULL COMMENT '商品份数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='套餐项目关系';
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '商品名称',
  `image` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '图片',
  `user_id` bigint NOT NULL COMMENT '主键',
  `dish_id` bigint DEFAULT NULL COMMENT '商品id',
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_flavor` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '规格',
  `number` int NOT NULL DEFAULT '1' COMMENT '数量',
  `amount` decimal(10,2) NOT NULL COMMENT '金额',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='购物车';
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openid` varchar(45) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '微信用户唯一标识',
  `name` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '姓名',
  `phone` varchar(11) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '手机号',
  `sex` varchar(2) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '性别',
  `id_number` varchar(18) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '身份证号',
  `avatar` varchar(500) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '头像',
  `create_time` datetime DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '账号状态 0禁用 1正常',
  PRIMARY KEY (`id`),
  KEY `idx_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='用户信息';

TRUNCATE TABLE address_book;
TRUNCATE TABLE category;
TRUNCATE TABLE dish;
TRUNCATE TABLE dish_flavor;
TRUNCATE TABLE employee;
TRUNCATE TABLE order_detail;
TRUNCATE TABLE orders;
TRUNCATE TABLE setmeal;
TRUNCATE TABLE setmeal_dish;
TRUNCATE TABLE shopping_cart;
TRUNCATE TABLE user;

-- ---------- 分类 ----------
INSERT INTO category (id, type, name, sort, status, create_time, update_time, create_user, update_user) VALUES
(11, 1, '主粮罐罐', 10, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(12, 1, '冻干零食', 9, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(13, 1, '猫砂清洁', 8, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(14, 1, '洗护香氛', 7, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(15, 1, '玩具出行', 6, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(16, 1, '单项护理', 5, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(21, 2, '洗护SPA', 3, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(22, 2, '健康护理', 2, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1),
(23, 2, '到家轻护理', 1, 1, '2026-11-01 10:00:00', '2026-11-01 10:00:00', 1, 1);

-- ---------- 商品 / 单项护理（dish） ----------
INSERT INTO dish (id, name, category_id, price, image, description, status, create_time, update_time, create_user, update_user) VALUES
(101, '布偶猫专属·鲜肉冻干双拼粮', 11, 89.00, '/images/p-ragdoll-food.jpg', '高蛋白低敏配方，鲜鸡肉搭配深海鱼冻干，添加牛磺酸与三文鱼油，呵护布偶猫的蓬松被毛与敏感肠胃。', 1, '2026-11-02 09:00:00', '2026-11-02 09:00:00', 1, 1),
(102, '全价主食罐·白肉鸡配方', 11, 19.90, '/images/p-can-chicken.jpg', '95% 动物性原料，慕斯质地好舔食，补水又补肉，挑嘴猫也爱的每日主食罐。', 1, '2026-11-02 09:05:00', '2026-11-02 09:05:00', 1, 1),
(103, '无谷鲜鸡肉全价猫粮', 11, 129.00, '/images/p-dryfood-grey.jpg', '单一鸡肉源、无谷低敏，添加益生元与车前子，帮助成猫维持理想体态与肠道健康。', 1, '2026-11-02 09:10:00', '2026-11-02 09:10:00', 1, 1),
(104, '幼猫羊奶粉·离乳期配方', 11, 79.00, '/images/p-kitten-milk.jpg', '接近母乳的羊奶配方，富含乳铁蛋白与 DHA，陪伴 1-6 月龄幼猫平稳度过离乳期。', 1, '2026-11-02 09:15:00', '2026-11-02 09:15:00', 1, 1),
(111, '冻干鸡胸肉粒', 12, 29.90, '/images/p-chicken-dry.jpg', '整块鸡胸低温冻干，0 添加色素与诱食剂，训练奖励、拌粮提鲜都合适。', 1, '2026-11-02 09:20:00', '2026-11-02 09:20:00', 1, 1),
(112, '三文鱼冻干小方', 12, 39.90, '/images/p-salmon-dry.jpg', '挪威三文鱼低温锁鲜，富含 Omega-3，咔滋一口，美毛又解馋。', 1, '2026-11-02 09:25:00', '2026-11-02 09:25:00', 1, 1),
(113, '猫草冻干棒棒糖', 12, 25.90, '/images/p-catgrass-pop.jpg', '猫草 + 木天蓼两种风味，帮助排毛球、舒缓情绪，一边舔一边解压。', 1, '2026-11-02 09:30:00', '2026-11-02 09:30:00', 1, 1),
(114, '烘烤鸭肉缠肉条', 12, 32.00, '/images/p-duck-strip.jpg', '低温慢烘鸭肉裹鸡肉，耐嚼有韧性，适合磨牙解闷与日常互动奖励。', 1, '2026-11-02 09:35:00', '2026-11-02 09:35:00', 1, 1),
(121, '豆腐混合猫砂·原味', 13, 49.90, '/images/p-tofu-litter.jpg', '豆腐砂 + 膨润土黄金配比，2 秒速吸结团不易碎，低粉尘配方，可冲马桶更好清理。', 1, '2026-11-02 09:40:00', '2026-11-02 09:40:00', 1, 1),
(122, '活性炭除臭猫砂', 13, 59.90, '/images/p-charcoal-litter.jpg', '椰壳活性炭加持，快速吸附异味分子，结团紧实不粘底，让小空间也保持清爽。', 1, '2026-11-02 09:45:00', '2026-11-02 09:45:00', 1, 1),
(123, '猫砂盆除臭小方', 13, 19.90, '/images/p-litter-deodor.jpg', '天然植物萃取除臭因子，放在砂盆边持续中和异味，透明小盒设计方便观察余量。', 1, '2026-11-02 09:50:00', '2026-11-02 09:50:00', 1, 1),
(124, '自动清洁猫砂垫', 13, 45.00, '/images/p-litter-mat.jpg', '双层蜂窝落砂结构，踩一踩自动收集带出的猫砂，环保 TPE 材质可水洗重复使用。', 1, '2026-11-02 09:55:00', '2026-11-02 09:55:00', 1, 1),
(131, '云朵柔顺免洗泡沫', 14, 69.00, '/images/p-foam.jpg', '无酒精温和配方，挤一挤揉一揉即可去污除味，怕水猫咪的日常清洁救星。', 1, '2026-11-02 10:00:00', '2026-11-02 10:00:00', 1, 1),
(132, '布偶猫专用蓬松护毛素', 14, 79.00, '/images/p-conditioner.jpg', '蚕丝蛋白 + 燕麦提取物，深层滋养长毛，减少打结与静电，洗后蓬松如云朵。', 1, '2026-11-02 10:05:00', '2026-11-02 10:05:00', 1, 1),
(133, '宠物温和洁耳液', 14, 45.00, '/images/p-ear-cleaner.jpg', '弱酸性配方，温和溶解耳垢，搭配柔软硅胶头，清洁耳道不刺激。', 1, '2026-11-02 10:10:00', '2026-11-02 10:10:00', 1, 1),
(134, '天然木质猫爪清洁刷', 14, 39.00, '/images/p-paw-brush.jpg', '天然剑麻与榉木手工制作，帮助猫咪磨爪清洁、减少抓挠沙发。', 1, '2026-11-02 10:15:00', '2026-11-02 10:15:00', 1, 1),
(141, '复古墨镜·猫界潮搭', 15, 29.90, '/images/p-sunglasses.jpg', 'UV400 镜片 + 轻量 TR 镜框，专属鼻托不压鼻梁，拍照出片又保护眼睛。', 1, '2026-11-02 10:20:00', '2026-11-02 10:20:00', 1, 1),
(142, '自嗨解闷羽毛逗猫棒', 15, 19.90, '/images/p-teaser.jpg', '天然羽毛与铃铛组合，弹性碳纤维杆身，轻松唤醒猫咪的捕猎本能。', 1, '2026-11-02 10:25:00', '2026-11-02 10:25:00', 1, 1),
(143, '云朵贝壳猫窝', 15, 159.00, '/images/p-cat-bed.jpg', '半封闭贝壳造型，加厚羊羔绒内衬，给猫咪一个温暖又有安全感的小角落。', 1, '2026-11-02 10:30:00', '2026-11-02 10:30:00', 1, 1),
(144, '轻便外出航空箱', 15, 199.00, '/images/p-carrier.jpg', '四面透气 + 可拆卸食盆，符合宠物出行需求，看诊、短途旅行都安心。', 1, '2026-11-02 10:35:00', '2026-11-02 10:35:00', 1, 1),
(151, '基础洁净洗护', 16, 68.00, '/images/s-basic-wash.jpg', '温和弱酸性洗护露，洁净去味同时保留皮肤屏障，适合日常定期洗护。', 1, '2026-11-02 10:40:00', '2026-11-02 10:40:00', 1, 1),
(152, '云朵泡泡SPA', 16, 98.00, '/images/s-bubble-spa.jpg', '绵密泡泡浴搭配微气泡水疗，深层清洁同时舒缓情绪，洗后毛发蓬松柔亮。', 1, '2026-11-02 10:45:00', '2026-11-02 10:45:00', 1, 1),
(153, '深层去浮毛护理', 16, 88.00, '/images/s-deshed.jpg', '专业去浮毛梳 + 吹护梳理，带走大量底绒浮毛，减少家里飞毛与毛球困扰。', 1, '2026-11-02 10:50:00', '2026-11-02 10:50:00', 1, 1),
(154, '耳眼口腔护理', 16, 48.00, '/images/s-ear-eye.jpg', '洁耳液清洁耳道，温和擦拭眼周分泌物，并做基础口腔检查与牙齿清洁。', 1, '2026-11-02 10:55:00', '2026-11-02 10:55:00', 1, 1),
(155, '指甲修剪与足底护理', 16, 38.00, '/images/s-nail.jpg', '圆头安全剪修剪指甲，修剪足底毛并涂抹护爪膏，防止滑倒与抓伤。', 1, '2026-11-02 11:00:00', '2026-11-02 11:00:00', 1, 1),
(156, '猫咪舒缓精油按摩', 16, 78.00, '/images/s-massage.jpg', '宠物专用复方精油，沿经络轻柔按摩，缓解紧张情绪，改善睡眠质量。', 1, '2026-11-02 11:05:00', '2026-11-02 11:05:00', 1, 1);

-- ---------- 规格（dish_flavor） ----------
INSERT INTO dish_flavor (id, dish_id, name, value) VALUES
(1, 101, '规格', '["1.5kg","5kg"]'),
(2, 102, '规格', '["85g×1罐","85g×6罐","85g×12罐"]'),
(3, 103, '规格', '["2kg","4kg"]'),
(4, 104, '规格', '["200g","400g"]'),
(5, 111, '规格', '["50g","120g"]'),
(6, 112, '规格', '["60g","150g"]'),
(7, 113, '规格', '["猫草味","木天蓼味"]'),
(8, 114, '规格', '["5支","12支"]'),
(9, 121, '规格', '["2.5kg×4袋","2.5kg×8袋"]'),
(10, 122, '规格', '["6L×4袋"]'),
(11, 123, '香型', '["雪松","白茶"]'),
(12, 131, '规格', '["150ml","300ml"]'),
(13, 132, '规格', '["250ml","500ml"]'),
(14, 141, '颜色', '["玳瑁色","玫瑰金"]'),
(15, 142, '规格', '["替换头×3","逗猫棒套装"]'),
(16, 143, '规格', '["M（建议8斤内）","L（建议15斤内）"]'),
(17, 144, '颜色', '["奶油白","雾霾蓝"]');

-- ---------- 护理套餐（setmeal） ----------
INSERT INTO setmeal (id, category_id, name, price, status, description, image, create_time, update_time, create_user, update_user) VALUES
(201, 21, '布偶猫·云朵SPA洗护套餐', 168.00, 1, '专为布偶猫等长毛猫设计：洁净洗护 + 云朵泡泡SPA + 指甲足底护理 + 舒缓精油按摩，护理师一对一上门。', '/images/svc-ragdoll-spa.jpg', '2026-11-03 09:00:00', '2026-11-03 09:00:00', 1, 1),
(202, 21, '长毛猫·深层去浮毛SPA', 198.00, 1, '换毛季救星：深层去浮毛 + 云朵泡泡SPA + 基础洁净洗护 + 耳眼口腔护理，告别满屋飞毛。', '/images/svc-longhair-spa.jpg', '2026-11-03 09:10:00', '2026-11-03 09:10:00', 1, 1),
(203, 21, '猫咪基础洁净洗护', 98.00, 1, '日常洁净首选：基础洁净洗护 + 指甲修剪与足底护理，约 40 分钟轻松搞定。', '/images/svc-basic-clean.jpg', '2026-11-03 09:20:00', '2026-11-03 09:20:00', 1, 1),
(204, 22, '老年/术后猫·温和护理', 228.00, 1, '低刺激洗护流程，避开伤口区域，全程轻柔操作，附耳眼口腔检查与舒缓按摩。', '/images/svc-senior.jpg', '2026-11-03 09:30:00', '2026-11-03 09:30:00', 1, 1),
(205, 22, '幼猫初见·安心洗护', 128.00, 1, '3-12 月龄幼猫专属：低敏洗护 + 耳眼口腔护理 + 指甲修剪，让猫咪第一次洗护就留下好印象。', '/images/svc-kitten.jpg', '2026-11-03 09:40:00', '2026-11-03 09:40:00', 1, 1),
(206, 23, '多猫家庭·到家护理日', 328.00, 1, '两只猫咪同享：基础洁净洗护×2 + 深层去浮毛 + 耳眼口腔护理 + 舒缓精油按摩，一次搞定全家毛孩子。', '/images/svc-multi-cat.jpg', '2026-11-03 09:50:00', '2026-11-03 09:50:00', 1, 1),
(207, 23, '周末轻护理·足不出户', 138.00, 1, '适合忙碌上班族：基础洁净洗护 + 指甲修剪 + 舒缓精油按摩，周末在家轻松完成。', '/images/svc-lite.jpg', '2026-11-03 10:00:00', '2026-11-03 10:00:00', 1, 1);

-- ---------- 套餐包含的护理项目（setmeal_dish） ----------
INSERT INTO setmeal_dish (id, setmeal_id, dish_id, name, price, copies) VALUES
(1, 201, 151, '基础洁净洗护', 68.00, 1),
(2, 201, 152, '云朵泡泡SPA', 98.00, 1),
(3, 201, 155, '指甲修剪与足底护理', 38.00, 1),
(4, 201, 156, '猫咪舒缓精油按摩', 78.00, 1),
(5, 202, 151, '基础洁净洗护', 68.00, 1),
(6, 202, 153, '深层去浮毛护理', 88.00, 1),
(7, 202, 152, '云朵泡泡SPA', 98.00, 1),
(8, 202, 154, '耳眼口腔护理', 48.00, 1),
(9, 203, 151, '基础洁净洗护', 68.00, 1),
(10, 203, 155, '指甲修剪与足底护理', 38.00, 1),
(11, 204, 151, '基础洁净洗护', 68.00, 1),
(12, 204, 154, '耳眼口腔护理', 48.00, 1),
(13, 204, 155, '指甲修剪与足底护理', 38.00, 1),
(14, 204, 156, '猫咪舒缓精油按摩', 78.00, 1),
(15, 205, 151, '基础洁净洗护', 68.00, 1),
(16, 205, 154, '耳眼口腔护理', 48.00, 1),
(17, 205, 155, '指甲修剪与足底护理', 38.00, 1),
(18, 206, 151, '基础洁净洗护', 68.00, 2),
(19, 206, 153, '深层去浮毛护理', 88.00, 1),
(20, 206, 154, '耳眼口腔护理', 48.00, 1),
(21, 206, 156, '猫咪舒缓精油按摩', 78.00, 1),
(22, 207, 151, '基础洁净洗护', 68.00, 1),
(23, 207, 155, '指甲修剪与足底护理', 38.00, 1),
(24, 207, 156, '猫咪舒缓精油按摩', 78.00, 1);

-- ---------- 员工 / 护理师 ----------
INSERT INTO employee (id, name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user) VALUES
(1, '管理员', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '13812312312', '1', '110101199001010047', 1, '2026-11-01 09:00:00', '2026-11-01 09:00:00', 1, 1),
(2, '林知夏', 'linzhixia', 'e10adc3949ba59abbe56e057f20f883e', '13800138021', '0', '440106199203154521', 1, '2026-11-05 10:00:00', '2026-11-05 10:00:00', 1, 1),
(3, '周予安', 'zhouyuan', 'e10adc3949ba59abbe56e057f20f883e', '13800138022', '1', '440106199508223312', 1, '2026-11-08 14:20:00', '2026-11-08 14:20:00', 1, 1),
(4, '陈一诺', 'chenyinuo', 'e10adc3949ba59abbe56e057f20f883e', '13800138023', '0', '440106199711092246', 1, '2026-11-12 11:10:00', '2026-11-12 11:10:00', 1, 1);

-- ---------- 用户 ----------
INSERT INTO user (id, openid, name, phone, sex, id_number, avatar, create_time, status) VALUES
(1, 'oMiaoUser0001', '林小满', '13800138000', '0', NULL, '/images/p-teaser.jpg', '2026-10-01 10:20:00', 1),
(2, 'oMiaoUser0002', '陈嘉木', '13900139000', '1', NULL, '/images/p-can-chicken.jpg', '2026-10-18 15:32:00', 1),
(3, 'oMiaoUser0003', '苏念', '13700137000', '0', NULL, '/images/p-foam.jpg', '2026-11-05 09:12:00', 1),
(4, 'oMiaoUser0004', '周予安', '13600136000', '1', NULL, '/images/p-sunglasses.jpg', '2026-11-23 20:45:00', 1),
(5, 'oMiaoUser0005', '阿橘的铲屎官', '13500135000', '0', NULL, '/images/p-litter-deodor.jpg', '2026-12-08 12:05:00', 1),
(6, 'oMiaoUser0006', '糯米团子', '13400134000', '1', NULL, '/images/p-ragdoll-food.jpg', '2026-12-14 18:30:00', 1);

-- ---------- 地址簿 ----------
INSERT INTO address_book (id, user_id, consignee, sex, phone, province_code, province_name, city_code, city_name, district_code, district_name, detail, label, is_default) VALUES
(1, 1, '林小满', '0', '13800138000', '440000', '广东省', '440100', '广州市', '440106', '天河区', '珠江新城花城大道 88 号保利心语 3 栋 1202', '家', 1),
(2, 1, '林小满', '0', '13800138000', '440000', '广东省', '440100', '广州市', '440106', '天河区', '体育西路 101 号维多利广场 A 座 2306', '公司', 0),
(3, 2, '陈嘉木', '1', '13900139000', '440000', '广东省', '440100', '广州市', '440105', '海珠区', '江南大道中 168 号蓝天里 2 栋 801', '家', 1),
(4, 3, '苏念', '0', '13700137000', '440000', '广东省', '440100', '广州市', '440106', '天河区', '天河北路 233 号中信广场公寓 1508', '家', 1);

-- ---------- 示例订单 ----------
INSERT INTO orders (id, number, status, user_id, address_book_id, order_time, checkout_time, pay_method, pay_status, amount, remark, phone, address, user_name, consignee, cancel_reason, rejection_reason, cancel_time, estimated_delivery_time, delivery_status, delivery_time, pack_amount, tableware_number, tableware_status) VALUES
(1, '20261210090001', 5, 1, 1, '2026-12-10 09:12:00', '2026-12-10 09:12:40', 1, 1, 148.80, '放门口即可，谢谢', '13800138000', '珠江新城花城大道 88 号保利心语 3 栋 1202', '林小满', '林小满', NULL, NULL, NULL, '2026-12-10 10:30:00', 1, '2026-12-10 10:05:00', 0, 0, 1),
(2, '20261212150002', 5, 1, 1, '2026-12-12 15:20:00', '2026-12-12 15:20:30', 2, 1, 237.00, '猫咪比较怕吹风机，麻烦轻声操作', '13800138000', '珠江新城花城大道 88 号保利心语 3 栋 1202', '林小满', '林小满', NULL, NULL, NULL, '2026-12-13 10:00:00', 0, '2026-12-13 11:20:00', 0, 0, 1),
(3, '20261216090503', 2, 1, 1, '2026-12-16 09:05:00', '2026-12-16 09:05:30', 1, 1, 98.00, '预约今天下午 2 点上门', '13800138000', '珠江新城花城大道 88 号保利心语 3 栋 1202', '林小满', '林小满', NULL, NULL, NULL, '2026-12-16 14:00:00', 0, NULL, 0, 0, 1),
(4, '20261216110504', 1, 1, 2, '2026-12-16 11:05:00', NULL, 1, 0, 79.80, NULL, '13800138000', '体育西路 101 号维多利广场 A 座 2306', '林小满', '林小满', NULL, NULL, NULL, '2026-12-16 16:00:00', 1, NULL, 0, 0, 1),
(5, '20261216083005', 3, 2, 3, '2026-12-16 08:30:00', '2026-12-16 08:30:20', 1, 1, 198.00, '长毛银渐层，掉毛比较多', '13900139000', '江南大道中 168 号蓝天里 2 栋 801', '陈嘉木', '陈嘉木', NULL, NULL, NULL, '2026-12-16 15:00:00', 0, NULL, 0, 0, 1),
(6, '20261216072006', 4, 3, 4, '2026-12-16 07:20:00', '2026-12-16 07:20:25', 2, 1, 228.00, '老年猫 12 岁，动作慢请多包涵', '13700137000', '天河北路 233 号中信广场公寓 1508', '苏念', '苏念', NULL, NULL, NULL, '2026-12-16 14:30:00', 0, NULL, 0, 0, 1),
(7, '20261215201007', 6, 1, 1, '2026-12-15 20:10:00', '2026-12-15 20:10:30', 1, 2, 19.90, NULL, '13800138000', '珠江新城花城大道 88 号保利心语 3 栋 1202', '林小满', '林小满', '用户取消', NULL, '2026-12-15 20:25:00', '2026-12-15 21:00:00', 1, NULL, 0, 0, 1);

INSERT INTO order_detail (id, name, image, order_id, dish_id, setmeal_id, dish_flavor, number, amount) VALUES
(1, '布偶猫专属·鲜肉冻干双拼粮', '/images/p-ragdoll-food.jpg', 1, 101, NULL, '1.5kg', 1, 89.00),
(2, '冻干鸡胸肉粒', '/images/p-chicken-dry.jpg', 1, 111, NULL, '50g', 2, 29.90),
(3, '布偶猫·云朵SPA洗护套餐', '/images/svc-ragdoll-spa.jpg', 2, NULL, 201, NULL, 1, 168.00),
(4, '云朵柔顺免洗泡沫', '/images/p-foam.jpg', 2, 131, NULL, '150ml', 1, 69.00),
(5, '猫咪基础洁净洗护', '/images/svc-basic-clean.jpg', 3, NULL, 203, NULL, 1, 98.00),
(6, '豆腐混合猫砂·原味', '/images/p-tofu-litter.jpg', 4, 121, NULL, '2.5kg×4袋', 1, 49.90),
(7, '冻干鸡胸肉粒', '/images/p-chicken-dry.jpg', 4, 111, NULL, '50g', 1, 29.90),
(8, '长毛猫·深层去浮毛SPA', '/images/svc-longhair-spa.jpg', 5, NULL, 202, NULL, 1, 198.00),
(9, '老年/术后猫·温和护理', '/images/svc-senior.jpg', 6, NULL, 204, NULL, 1, 228.00),
(10, '全价主食罐·白肉鸡配方', '/images/p-can-chicken.jpg', 7, 102, NULL, '85g×1罐', 1, 19.90);
