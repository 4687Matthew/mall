CREATE DATABASE IF NOT EXISTS mall;
USE mall;

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for ad_items
-- ----------------------------
DROP TABLE IF EXISTS `ad_items`;
CREATE TABLE `ad_items` (
                            `id` int NOT NULL AUTO_INCREMENT,
                            `name` varchar(100) DEFAULT NULL,
                            `type` int DEFAULT NULL COMMENT '分类，1页推广,2列表页推广',
                            `sku_id` varchar(60) DEFAULT NULL COMMENT '展示的产品(对应sku)',
                            `sort` int DEFAULT NULL COMMENT '排序',
                            PRIMARY KEY (`id`),
                            KEY `fk_ad_sku` (`sku_id`),
                            CONSTRAINT `fk_ad_sku` FOREIGN KEY (`sku_id`) REFERENCES `sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
                           `id` int NOT NULL AUTO_INCREMENT COMMENT '地址ID',
                           `username` varchar(50) DEFAULT NULL COMMENT '用户名',
                           `provinceid` varchar(20) DEFAULT NULL COMMENT '省',
                           `cityid` varchar(20) DEFAULT NULL COMMENT '市',
                           `areaid` varchar(20) DEFAULT NULL COMMENT '县/区',
                           `phone` varchar(20) DEFAULT NULL COMMENT '电话',
                           `address` varchar(200) DEFAULT NULL COMMENT '详细地址',
                           `contact` varchar(50) DEFAULT NULL COMMENT '联系人',
                           `is_default` int DEFAULT NULL COMMENT '是否是默认地址，1:默认，0:否',
                           PRIMARY KEY (`id`),
                           KEY `fk_addr_province` (`provinceid`),
                           KEY `fk_addr_city` (`cityid`),
                           KEY `fk_addr_area` (`areaid`),
                           CONSTRAINT `fk_addr_area` FOREIGN KEY (`areaid`) REFERENCES `areas` (`areaid`) ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT `fk_addr_city` FOREIGN KEY (`cityid`) REFERENCES `cities` (`cityid`) ON DELETE RESTRICT ON UPDATE CASCADE,
                           CONSTRAINT `fk_addr_province` FOREIGN KEY (`provinceid`) REFERENCES `provinces` (`provinceid`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for areas
-- ----------------------------
DROP TABLE IF EXISTS `areas`;
CREATE TABLE `areas` (
                         `areaid` varchar(20) NOT NULL COMMENT '区域ID',
                         `area` varchar(50) NOT NULL COMMENT '区域名称',
                         `cityid` varchar(20) NOT NULL COMMENT '城市ID',
                         PRIMARY KEY (`areaid`),
                         KEY `fk_area_city` (`cityid`),
                         CONSTRAINT `fk_area_city` FOREIGN KEY (`cityid`) REFERENCES `cities` (`cityid`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='行政区域县区信息表';

-- ----------------------------
-- Table structure for brand
-- ----------------------------
DROP TABLE IF EXISTS `brand`;
CREATE TABLE `brand` (
                         `id` int NOT NULL AUTO_INCREMENT COMMENT '品牌id',
                         `name` varchar(100) NOT NULL COMMENT '品牌名称',
                         `image` varchar(1000) DEFAULT '' COMMENT '品牌图片地址',
                         `initial` varchar(1) DEFAULT '' COMMENT '品牌的首字母',
                         `sort` int DEFAULT NULL COMMENT '排序',
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=325483 DEFAULT CHARSET=utf8mb3 COMMENT='品牌表';

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
                            `id` int NOT NULL AUTO_INCREMENT COMMENT '分类ID',
                            `name` varchar(50) DEFAULT NULL COMMENT '分类名称',
                            `sort` int DEFAULT NULL COMMENT '排序',
                            `parent_id` int DEFAULT NULL COMMENT '上级ID',
                            PRIMARY KEY (`id`),
                            KEY `parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11189 DEFAULT CHARSET=utf8mb3 COMMENT='商品类目';

-- ----------------------------
-- Table structure for category_brand
-- ----------------------------
DROP TABLE IF EXISTS `category_brand`;
CREATE TABLE `category_brand` (
                                  `category_id` int NOT NULL COMMENT '分类ID',
                                  `brand_id` int NOT NULL COMMENT '品牌ID',
                                  PRIMARY KEY (`brand_id`,`category_id`),
                                  KEY `fk_cb_category` (`category_id`),
                                  CONSTRAINT `fk_cb_brand` FOREIGN KEY (`brand_id`) REFERENCES `brand` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                                  CONSTRAINT `fk_cb_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for cities
-- ----------------------------
DROP TABLE IF EXISTS `cities`;
CREATE TABLE `cities` (
                          `cityid` varchar(20) NOT NULL COMMENT '城市ID',
                          `city` varchar(50) NOT NULL COMMENT '城市名称',
                          `provinceid` varchar(20) NOT NULL COMMENT '省份ID',
                          PRIMARY KEY (`cityid`),
                          KEY `fk_city_province` (`provinceid`),
                          CONSTRAINT `fk_city_province` FOREIGN KEY (`provinceid`) REFERENCES `provinces` (`provinceid`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='行政区域地州市信息表';

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
                         `id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '订单id',
                         `total_num` int DEFAULT NULL COMMENT '数量合计',
                         `moneys` int DEFAULT NULL COMMENT '金额合计',
                         `pay_type` varchar(1) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '支付类型，1:在线支付，0:货到付款',
                         `create_time` datetime DEFAULT NULL COMMENT '订单创建时间',
                         `update_time` datetime DEFAULT NULL COMMENT '订单更新时间',
                         `pay_time` datetime DEFAULT NULL COMMENT '付款时间',
                         `consign_time` datetime DEFAULT NULL COMMENT '发货时间',
                         `end_time` datetime DEFAULT NULL COMMENT '交易完成时间',
                         `username` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '用户名称',
                         `recipients` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '收货人',
                         `recipients_mobile` varchar(12) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '收货人手机',
                         `recipients_address` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '收货人地址',
                         `weixin_transaction_id` varchar(30) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '交易流水号',
                         `order_status` int DEFAULT NULL COMMENT '订单状态，0:未完成，1:已完成，2:已退货',
                         `pay_status` int DEFAULT NULL COMMENT '支付状态，0:未支付，1:已支付，2:支付失败',
                         `is_delete` int DEFAULT NULL COMMENT '是否删除',
                         PRIMARY KEY (`id`),
                         KEY `create_time` (`create_time`),
                         KEY `status` (`order_status`),
                         KEY `payment_type` (`pay_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin;

-- ----------------------------
-- Table structure for order_sku
-- ----------------------------
DROP TABLE IF EXISTS `order_sku`;
CREATE TABLE `order_sku` (
                             `id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'ID',
                             `category_one_id` int DEFAULT NULL COMMENT '1级分类',
                             `category_two_id` int DEFAULT NULL COMMENT '2级分类',
                             `category_three_id` int DEFAULT NULL COMMENT '3级分类',
                             `spu_id` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT 'SPU_ID',
                             `sku_id` varchar(60) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL,
                             `order_id` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '订单ID',
                             `name` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '商品名称',
                             `price` int DEFAULT NULL COMMENT '单价',
                             `num` int DEFAULT NULL COMMENT '数量',
                             `money` int DEFAULT NULL COMMENT '总金额',
                             `image` varchar(200) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL COMMENT '图片地址',
                             PRIMARY KEY (`id`),
                             KEY `item_id` (`sku_id`),
                             KEY `order_id` (`order_id`),
                             KEY `idx_order_sku_sku` (`sku_id`),
                             KEY `idx_order_sku_order` (`order_id`),
                             CONSTRAINT `fk_ordersku_sku` FOREIGN KEY (`sku_id`) REFERENCES `sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin;

-- ----------------------------
-- Table structure for provinces
-- ----------------------------
DROP TABLE IF EXISTS `provinces`;
CREATE TABLE `provinces` (
                             `provinceid` varchar(20) NOT NULL COMMENT '省份ID',
                             `province` varchar(50) NOT NULL COMMENT '省份名称',
                             PRIMARY KEY (`provinceid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='省份信息表';

-- ----------------------------
-- Table structure for seckill_goods
-- ----------------------------
DROP TABLE IF EXISTS `seckill_goods`;
CREATE TABLE `seckill_goods` (
                                 `id` varchar(60) NOT NULL COMMENT '主键',
                                 `spu_id` varchar(60) DEFAULT NULL COMMENT 'SPU ID',
                                 `sku_id` varchar(60) DEFAULT NULL COMMENT 'SKU ID',
                                 `name` varchar(100) DEFAULT NULL COMMENT '标题',
                                 `images` varchar(150) DEFAULT NULL COMMENT '商品图片',
                                 `price` int DEFAULT NULL COMMENT '原价格',
                                 `seckill_price` double(20,2) DEFAULT NULL COMMENT '秒杀价格',
                                 `create_time` datetime DEFAULT NULL COMMENT '添加日期',
                                 `start_time` datetime DEFAULT NULL COMMENT '开始时间',
                                 `end_time` datetime DEFAULT NULL COMMENT '结束时间',
                                 `num` int DEFAULT NULL COMMENT '秒杀商品数',
                                 `store_count` int DEFAULT NULL COMMENT '剩余库存数',
                                 `content` varchar(2000) DEFAULT NULL COMMENT '描述',
                                 PRIMARY KEY (`id`),
                                 KEY `fk_seckillg_spu` (`spu_id`),
                                 KEY `fk_seckillg_sku` (`sku_id`),
                                 CONSTRAINT `fk_seckillg_sku` FOREIGN KEY (`sku_id`) REFERENCES `sku` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                                 CONSTRAINT `fk_seckillg_spu` FOREIGN KEY (`spu_id`) REFERENCES `spu` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for seckill_order
-- ----------------------------
DROP TABLE IF EXISTS `seckill_order`;
CREATE TABLE `seckill_order` (
                                 `id` varchar(60) NOT NULL COMMENT '主键',
                                 `seckill_goods_id` varchar(60) DEFAULT NULL COMMENT '秒杀商品ID',
                                 `money` int DEFAULT NULL COMMENT '支付金额',
                                 `username` varchar(50) DEFAULT NULL COMMENT '用户',
                                 `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                 `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
                                 `status` int DEFAULT NULL COMMENT '状态，0:未支付，1:已支付',
                                 `weixin_transaction_id` varchar(30) DEFAULT NULL COMMENT '交易流水号',
                                 PRIMARY KEY (`id`),
                                 KEY `fk_seckillo_goods` (`seckill_goods_id`),
                                 CONSTRAINT `fk_seckillo_goods` FOREIGN KEY (`seckill_goods_id`) REFERENCES `seckill_goods` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for sku
-- ----------------------------
DROP TABLE IF EXISTS `sku`;
CREATE TABLE `sku` (
                       `id` varchar(60) NOT NULL COMMENT '商品id',
                       `name` varchar(200) NOT NULL COMMENT 'SKU名称',
                       `price` int NOT NULL DEFAULT '1' COMMENT '价格(分)',
                       `num` int DEFAULT '100' COMMENT '库存数量',
                       `image` varchar(200) DEFAULT NULL COMMENT '商品图片',
                       `images` varchar(2000) DEFAULT NULL COMMENT '商品图片列表',
                       `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                       `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                       `spu_id` varchar(60) DEFAULT NULL COMMENT 'SPUID',
                       `category_id` int DEFAULT NULL COMMENT '类目ID',
                       `category_name` varchar(200) DEFAULT NULL COMMENT '类目名称',
                       `brand_name` varchar(100) DEFAULT NULL COMMENT '品牌名称',
                       `sku_attribute` varchar(200) DEFAULT NULL COMMENT '规格',
                       `status` int DEFAULT '1' COMMENT '商品状态 1-正常，2-下架，3-删除',
                       PRIMARY KEY (`id`),
                       KEY `cid` (`category_id`),
                       KEY `status` (`status`),
                       KEY `updated` (`update_time`),
                       KEY `fk_sku_spu` (`spu_id`),
                       CONSTRAINT `fk_sku_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT `fk_sku_spu` FOREIGN KEY (`spu_id`) REFERENCES `spu` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='商品表';

-- ----------------------------
-- Table structure for sku_attribute
-- ----------------------------
DROP TABLE IF EXISTS `sku_attribute`;
CREATE TABLE `sku_attribute` (
                                 `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
                                 `name` varchar(50) DEFAULT NULL COMMENT '属性名称',
                                 `options` varchar(2000) DEFAULT NULL COMMENT '属性选项',
                                 `sort` int DEFAULT NULL COMMENT '排序',
                                 `category_id` varchar(100) DEFAULT NULL COMMENT '分类ID集合',
                                 PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=145 DEFAULT CHARSET=utf8mb3;

-- ----------------------------
-- Table structure for spu
-- ----------------------------
DROP TABLE IF EXISTS `spu`;
CREATE TABLE `spu` (
                       `id` varchar(60) NOT NULL COMMENT '主键',
                       `name` varchar(100) DEFAULT NULL COMMENT 'SPU名',
                       `intro` varchar(200) DEFAULT NULL COMMENT '商品简介',
                       `brand_id` int DEFAULT NULL COMMENT '品牌ID',
                       `category_one_id` int DEFAULT NULL COMMENT '一级分类',
                       `category_two_id` int DEFAULT NULL COMMENT '二级分类',
                       `category_three_id` int DEFAULT NULL COMMENT '三级分类',
                       `images` varchar(1000) DEFAULT NULL COMMENT '图片列表',
                       `after_sales_service` varchar(50) DEFAULT NULL COMMENT '售后服务',
                       `content` longtext COMMENT '介绍',
                       `attribute_list` varchar(3000) DEFAULT NULL COMMENT '规格列表',
                       `is_marketable` int DEFAULT '0' COMMENT '是否上架, 0已下架，1已上架',
                       `is_delete` int DEFAULT '0' COMMENT '是否删除, 0:未删除，1:已删除',
                       `status` int DEFAULT '0' COMMENT '审核状态，0:未审核，1:已审核，2:审核不通过',
                       PRIMARY KEY (`id`),
                       KEY `fk_spu_brand` (`brand_id`),
                       KEY `fk_spu_cate1` (`category_one_id`),
                       KEY `fk_spu_cate2` (`category_two_id`),
                       KEY `fk_spu_cate3` (`category_three_id`),
                       CONSTRAINT `fk_spu_brand` FOREIGN KEY (`brand_id`) REFERENCES `brand` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT `fk_spu_cate1` FOREIGN KEY (`category_one_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT `fk_spu_cate2` FOREIGN KEY (`category_two_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
                       CONSTRAINT `fk_spu_cate3` FOREIGN KEY (`category_three_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;