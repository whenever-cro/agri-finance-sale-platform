-- 融销通数据库初始化脚本
-- 依据《数据库设计说明书》4.3 表结构设计、4.4 索引设计生成：20 张表、29 个索引
-- InnoDB / utf8mb4 / utf8mb4_general_ci；字段级外键语义由 Service 层校验，不建物理外键。

CREATE DATABASE IF NOT EXISTS rongxiaotong DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE rongxiaotong;

-- 表 4-1 sys_user（用户表）
CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
  `username` VARCHAR(32) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(64) NOT NULL COMMENT 'BCrypt 加盐哈希后的密码',
  `role` TINYINT NOT NULL COMMENT '角色：1农户 2投资方 3合作方 9管理员',
  `real_name` VARCHAR(32) COMMENT '真实姓名',
  `phone` VARCHAR(20) COMMENT '手机号',
  `id_card` VARCHAR(32) COMMENT '身份证号（脱敏存储）',
  `region` VARCHAR(64) COMMENT '所属区域，融资联合组匹配依据',
  `scale_level` TINYINT COMMENT '经营规模等级：1小 2中 3大',
  `verify_status` TINYINT NOT NULL DEFAULT 0 COMMENT '实名认证：0未认证 1待审核 2已认证 3驳回',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：0禁用 1正常',
  `avatar` VARCHAR(255) COMMENT '头像图片 URL',
  `created_at` DATETIME NOT NULL COMMENT '注册时间',
  `updated_at` DATETIME NOT NULL COMMENT '最后更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_status` (`role`,`status`),
  KEY `idx_region_scale` (`region`,`scale_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- 表 4-2 finance_apply（融资申请表）
CREATE TABLE IF NOT EXISTS `finance_apply` (
  `apply_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '融资申请ID',
  `farmer_id` BIGINT NOT NULL COMMENT '申请农户',
  `amount` DECIMAL(12,2) NOT NULL COMMENT '申请金额（元）',
  `purpose` VARCHAR(200) NOT NULL COMMENT '融资用途',
  `term` INT NOT NULL COMMENT '融资期限（月）',
  `repay_source` VARCHAR(300) COMMENT '还款来源说明',
  `group_id` BIGINT COMMENT '所属联合组',
  `credit_score` DECIMAL(5,2) COMMENT '信用评分（0~100）',
  `credit_limit` DECIMAL(12,2) COMMENT '授信额度（元）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待评估 1待匹配 2待审核 3通过 4驳回 5已放款 6已撤回 7已结清',
  `submit_time` DATETIME NOT NULL COMMENT '提交时间',
  `update_time` DATETIME NOT NULL COMMENT '状态更新时间',
  PRIMARY KEY (`apply_id`),
  KEY `idx_farmer_status` (`farmer_id`,`status`),
  KEY `idx_status_submit` (`status`,`submit_time`),
  KEY `idx_group` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='融资申请表';

-- 表 4-3 finance_material（融资申请资料表）
CREATE TABLE IF NOT EXISTS `finance_material` (
  `material_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
  `apply_id` BIGINT NOT NULL COMMENT '所属融资申请',
  `type` TINYINT NOT NULL COMMENT '资料类型：1身份证 2经营证明 3土地合同 4银行流水 5其他',
  `file_name` VARCHAR(128) NOT NULL COMMENT '原始文件名',
  `file_url` VARCHAR(255) NOT NULL COMMENT 'OBS 访问地址',
  `upload_time` DATETIME NOT NULL COMMENT '上传时间',
  PRIMARY KEY (`material_id`),
  KEY `idx_apply` (`apply_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='融资申请资料表';

-- 表 4-4 match_group（联合组表）
CREATE TABLE IF NOT EXISTS `match_group` (
  `group_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '联合组ID',
  `group_name` VARCHAR(64) NOT NULL COMMENT '联合组名称',
  `region` VARCHAR(64) NOT NULL COMMENT '所属区域',
  `target_amount` DECIMAL(12,2) COMMENT '组合申请目标额度（元）',
  `total_limit` DECIMAL(12,2) COMMENT '组合授信额度（元）',
  `member_count` INT NOT NULL DEFAULT 0 COMMENT '成员数量',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0组建中 1已确认 2已解散',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`group_id`),
  KEY `idx_region_status` (`region`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='联合组表';

-- 表 4-5 match_group_member（联合组成员表）
CREATE TABLE IF NOT EXISTS `match_group_member` (
  `member_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成员记录ID',
  `group_id` BIGINT NOT NULL COMMENT '所属联合组',
  `farmer_id` BIGINT NOT NULL COMMENT '成员农户',
  `apply_id` BIGINT COMMENT '关联融资申请',
  `member_limit` DECIMAL(12,2) COMMENT '成员个人授信额度（元）',
  `confirm_status` TINYINT NOT NULL DEFAULT 0 COMMENT '确认状态：0待确认 1已确认 2拒绝',
  `join_time` DATETIME COMMENT '入组确认时间',
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `uk_group_farmer` (`group_id`,`farmer_id`),
  KEY `idx_farmer` (`farmer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='联合组成员表';

-- 表 4-6 audit_record（审核记录表）
CREATE TABLE IF NOT EXISTS `audit_record` (
  `audit_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '审核记录ID',
  `apply_id` BIGINT NOT NULL COMMENT '被审核的融资申请',
  `auditor_id` BIGINT NOT NULL COMMENT '审核人（投资方）',
  `result` TINYINT NOT NULL COMMENT '审核结果：1通过 2驳回 3补材料',
  `opinion` VARCHAR(500) COMMENT '审核意见',
  `risk_snapshot` TEXT COMMENT '审核时风控数据快照（JSON）',
  `audit_time` DATETIME NOT NULL COMMENT '审核时间',
  PRIMARY KEY (`audit_id`),
  KEY `idx_apply_time` (`apply_id`,`audit_time`),
  KEY `idx_auditor` (`auditor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核记录表';

-- 表 4-7 loan_order（融资订单表）
CREATE TABLE IF NOT EXISTS `loan_order` (
  `loan_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '融资订单ID',
  `apply_id` BIGINT COMMENT '对应融资申请',
  `investor_id` BIGINT NOT NULL COMMENT '放款投资方',
  `loan_amount` DECIMAL(12,2) NOT NULL COMMENT '实际放款金额（元）',
  `interest_rate` DECIMAL(5,2) COMMENT '年化利率（%）',
  `term` INT NOT NULL COMMENT '期限（月）',
  `disburse_channel` VARCHAR(64) COMMENT '放款渠道说明',
  `disburse_time` DATETIME COMMENT '放款时间',
  `track_status` VARCHAR(128) COMMENT '放款进度节点说明',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待放款 1已放款 2还款中 3已结清 4逾期',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`loan_id`),
  UNIQUE KEY `uk_apply` (`apply_id`),
  KEY `idx_investor_status` (`investor_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='融资订单表';

-- 表 4-8 repayment_plan（还款计划表）
CREATE TABLE IF NOT EXISTS `repayment_plan` (
  `plan_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `loan_id` BIGINT NOT NULL COMMENT '所属融资订单',
  `period_no` INT NOT NULL COMMENT '期数（从1开始）',
  `due_date` DATE NOT NULL COMMENT '应还日期',
  `principal` DECIMAL(12,2) NOT NULL COMMENT '应还本金（元）',
  `interest` DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '应还利息（元）',
  `total` DECIMAL(12,2) NOT NULL COMMENT '应还合计（元）',
  `repay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '还款状态：0未还 1已还 2逾期',
  `repay_time` DATETIME COMMENT '实际还款时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_loan_due` (`loan_id`,`due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='还款计划表';

-- 表 4-9 goods（商品表）
CREATE TABLE IF NOT EXISTS `goods` (
  `goods_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `seller_id` BIGINT NOT NULL COMMENT '发布农户',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `category` VARCHAR(32) NOT NULL COMMENT '商品品类',
  `price` DECIMAL(10,2) NOT NULL COMMENT '销售单价（元）',
  `unit` VARCHAR(16) COMMENT '计量单位',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `cover_url` VARCHAR(255) COMMENT '封面图片 URL',
  `description` TEXT COMMENT '商品描述',
  `region` VARCHAR(64) COMMENT '产地',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0下架 1上架 2违规下架',
  `sales` INT NOT NULL DEFAULT 0 COMMENT '累计销量',
  `create_time` DATETIME NOT NULL COMMENT '发布时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`goods_id`),
  KEY `idx_category_status_sales` (`category`,`status`,`sales`),
  KEY `idx_seller` (`seller_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品表';

-- 表 4-10 cart（购物车表）
CREATE TABLE IF NOT EXISTS `cart` (
  `cart_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车条目ID',
  `buyer_id` BIGINT NOT NULL COMMENT '买家',
  `goods_id` BIGINT NOT NULL COMMENT '商品',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `create_time` DATETIME NOT NULL COMMENT '加入时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `uk_buyer_goods` (`buyer_id`,`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='购物车表';

-- 表 4-11 shop_order（订单表）
CREATE TABLE IF NOT EXISTS `shop_order` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '业务订单号',
  `buyer_id` BIGINT NOT NULL COMMENT '买家',
  `seller_id` BIGINT NOT NULL COMMENT '卖家农户',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额（元）',
  `pay_amount` DECIMAL(10,2) COMMENT '实付金额（元）',
  `address` VARCHAR(255) NOT NULL COMMENT '收货地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待付款 1待接单 2已接单 3已发货 4已完成 5已取消 6已拒单',
  `pay_time` DATETIME COMMENT '支付时间',
  `accept_time` DATETIME COMMENT '接单时间',
  `ship_time` DATETIME COMMENT '发货时间',
  `finish_time` DATETIME COMMENT '完成时间',
  `logistics_company` VARCHAR(64) COMMENT '物流公司',
  `tracking_no` VARCHAR(64) COMMENT '运单号',
  `create_time` DATETIME NOT NULL COMMENT '下单时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer_status` (`buyer_id`,`status`),
  KEY `idx_seller_status` (`seller_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- 表 4-12 order_item（订单明细表）
CREATE TABLE IF NOT EXISTS `order_item` (
  `item_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` BIGINT NOT NULL COMMENT '所属订单',
  `goods_id` BIGINT NOT NULL COMMENT '商品',
  `goods_name` VARCHAR(100) NOT NULL COMMENT '商品名称快照',
  `price` DECIMAL(10,2) NOT NULL COMMENT '成交单价快照（元）',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计金额（元）',
  PRIMARY KEY (`item_id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单明细表';

-- 表 4-13 purchase_demand（采购需求表）
CREATE TABLE IF NOT EXISTS `purchase_demand` (
  `demand_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '采购需求ID',
  `buyer_id` BIGINT NOT NULL COMMENT '发布方（合作方）',
  `category` VARCHAR(32) NOT NULL COMMENT '采购品类',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '采购数量',
  `unit` VARCHAR(16) COMMENT '计量单位',
  `price` DECIMAL(10,2) COMMENT '意向单价（元）',
  `region` VARCHAR(64) COMMENT '期望产地',
  `deadline` DATE COMMENT '报价截止日期',
  `description` VARCHAR(500) COMMENT '需求说明',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0进行中 1已匹配 2已关闭',
  `create_time` DATETIME NOT NULL COMMENT '发布时间',
  PRIMARY KEY (`demand_id`),
  KEY `idx_category_status` (`category`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购需求表';

-- 表 4-14 purchase_response（采购需求响应表）
CREATE TABLE IF NOT EXISTS `purchase_response` (
  `response_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '响应ID',
  `demand_id` BIGINT NOT NULL COMMENT '对应采购需求',
  `farmer_id` BIGINT NOT NULL COMMENT '响应农户',
  `goods_id` BIGINT COMMENT '关联商品',
  `price` DECIMAL(10,2) NOT NULL COMMENT '报价（元）',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '可供数量',
  `note` VARCHAR(300) COMMENT '响应说明',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待选择 1已采纳 2未采纳',
  `create_time` DATETIME NOT NULL COMMENT '响应时间',
  PRIMARY KEY (`response_id`),
  KEY `idx_demand` (`demand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购需求响应表';

-- 表 4-15 knowledge_article（知识文章表）
CREATE TABLE IF NOT EXISTS `knowledge_article` (
  `article_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `author_id` BIGINT NOT NULL COMMENT '作者',
  `title` VARCHAR(120) NOT NULL COMMENT '文章标题',
  `category` VARCHAR(32) NOT NULL COMMENT '分类（作物/技术）',
  `content` LONGTEXT NOT NULL COMMENT '正文内容',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '阅读量',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已下架',
  `publish_time` DATETIME COMMENT '发布时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`article_id`),
  KEY `idx_category_status_time` (`category`,`status`,`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='知识文章表';

-- 表 4-16 question（问答表）
CREATE TABLE IF NOT EXISTS `question` (
  `question_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `asker_id` BIGINT NOT NULL COMMENT '提问人',
  `title` VARCHAR(120) NOT NULL COMMENT '问题标题',
  `content` TEXT NOT NULL COMMENT '问题描述',
  `images` VARCHAR(500) COMMENT '附图地址，多张以逗号分隔',
  `expert_id` BIGINT COMMENT '指派专家',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待回答 1已回答 2已解决',
  `answer_count` INT NOT NULL DEFAULT 0 COMMENT '回复数量',
  `create_time` DATETIME NOT NULL COMMENT '提问时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`question_id`),
  KEY `idx_status_time` (`status`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='问答表';

-- 表 4-17 answer（回复表）
CREATE TABLE IF NOT EXISTS `answer` (
  `answer_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '回复ID',
  `question_id` BIGINT NOT NULL COMMENT '所属问题',
  `responder_id` BIGINT NOT NULL COMMENT '回复人',
  `content` TEXT NOT NULL COMMENT '回复内容',
  `parent_id` BIGINT COMMENT '上级回复ID，用于追问',
  `is_expert` TINYINT NOT NULL DEFAULT 0 COMMENT '是否专家回复：0否 1是',
  `create_time` DATETIME NOT NULL COMMENT '回复时间',
  PRIMARY KEY (`answer_id`),
  KEY `idx_question` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='回复表';

-- 表 4-18 expert（专家表）
CREATE TABLE IF NOT EXISTS `expert` (
  `expert_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '专家ID',
  `user_id` BIGINT COMMENT '关联登录账号，可为空',
  `name` VARCHAR(32) NOT NULL COMMENT '专家姓名',
  `field` VARCHAR(64) NOT NULL COMMENT '擅长领域',
  `title` VARCHAR(64) COMMENT '职称',
  `intro` VARCHAR(500) COMMENT '个人简介',
  `rating` DECIMAL(3,2) NOT NULL DEFAULT 5.00 COMMENT '评分（0~5）',
  `answered_count` INT NOT NULL DEFAULT 0 COMMENT '累计解答数',
  `avatar` VARCHAR(255) COMMENT '头像 URL',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0停用 1正常',
  PRIMARY KEY (`expert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专家表';

-- 表 4-19 appointment（预约表）
CREATE TABLE IF NOT EXISTS `appointment` (
  `appointment_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `farmer_id` BIGINT NOT NULL COMMENT '预约农户',
  `expert_id` BIGINT NOT NULL COMMENT '预约专家',
  `appoint_time` DATETIME NOT NULL COMMENT '预约时间',
  `topic` VARCHAR(200) COMMENT '咨询事项',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待确认 1已确认 2已拒绝 3已完成 4已取消',
  `create_time` DATETIME NOT NULL COMMENT '提交时间',
  PRIMARY KEY (`appointment_id`),
  KEY `idx_expert_time` (`expert_id`,`appoint_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='预约表';

-- 表 4-20 notice（公告表）
CREATE TABLE IF NOT EXISTS `notice` (
  `notice_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `admin_id` BIGINT NOT NULL COMMENT '发布管理员',
  `title` VARCHAR(120) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告正文',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已下线',
  `publish_time` DATETIME COMMENT '发布时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`notice_id`),
  KEY `idx_status_time` (`status`,`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';

-- 视图设计、Redis 缓存键设计与容量规划详见《数据库设计说明书》4.5~4.7 节。
