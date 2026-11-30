-- 融销通 前后端全功能演示数据（幂等，可重复执行）
-- 依据 sql/schema.sql 表结构生成；主键显式指定为 101 起，配合 INSERT IGNORE 避免与原有数据冲突。
-- 新增账号密码统一为 123456，下方 password 为该密码的 BCrypt 哈希（jBCrypt 0.4 生成）。
-- 执行方式：mysql -uroot -p rongxiaotong < sql/demo-data.sql
USE rongxiaotong;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- 1. 演示账号：管理员 / 合作方（已认证 + 待审核）/ 专家登录账号
--    role: 1农户 2投资方 3合作方 9管理员
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO sys_user
  (user_id, username, password, role, real_name, phone, region, scale_level, verify_status, status, created_at, updated_at) VALUES
  (101, 'admin01',   '$2a$10$bJzyerUSoQZ9ykRvezVV.uBiOxLvrORdJgr77KREkCqAev8QO1zLC', 9, '平台管理员',     '13800000001', '广西桂林', 3, 2, 1, NOW(), NOW()),
  (102, 'partner01', '$2a$10$bJzyerUSoQZ9ykRvezVV.uBiOxLvrORdJgr77KREkCqAev8QO1zLC', 3, '桂林供销合作社', '13800000002', '广西桂林', 3, 2, 1, NOW(), NOW()),
  (103, 'partner02', '$2a$10$bJzyerUSoQZ9ykRvezVV.uBiOxLvrORdJgr77KREkCqAev8QO1zLC', 3, '桂北农产品贸易', '13800000003', '广西桂林', 2, 1, 1, NOW(), NOW()),
  (104, 'expert01',  '$2a$10$bJzyerUSoQZ9ykRvezVV.uBiOxLvrORdJgr77KREkCqAev8QO1zLC', 1, '李农艺',         '13800000004', '广西桂林', 2, 2, 1, NOW(), NOW());

-- ---------------------------------------------------------------------------
-- 2. 农技专家（user_id=104 绑定 expert01，使其回复被标记为「专家回复」）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO expert (expert_id, user_id, name, field, title, intro, rating, answered_count, status) VALUES
  (1, 104, '李农艺', '水稻种植',   '高级农艺师', '从事水稻栽培与田间管理研究 15 年，擅长分蘖期水肥调控与高产栽培。', 4.90, 12, 1),
  (2, NULL, '王果蔬', '果蔬栽培',   '农艺师',     '长期服务桂北柑橘与蔬菜产区，熟悉采后分级与保鲜运输。',           4.75,  8, 1),
  (3, NULL, '陈植保', '病虫害防治', '副研究员',   '主攻水稻稻瘟病、柑橘溃疡病的绿色防控与统防统治。',               4.85, 15, 1);

-- ---------------------------------------------------------------------------
-- 3. 在售商品（供商城、购物车、下单与采购智能匹配使用）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO goods
  (goods_id, seller_id, name, category, price, unit, stock, cover_url, description, region, status, sales, create_time, update_time) VALUES
  (101, 1, '灵川优质早稻米 5kg', '水稻', 38.00, '袋', 200, '', '产自桂林灵川，当季新米，颗粒饱满。', '广西桂林', 1, 36, NOW(), NOW()),
  (102, 1, '大圩砂糖橘 10斤装', '柑橘', 45.00, '箱', 150, '', '大圩镇果园直供，皮薄多汁，现摘现发。', '广西桂林', 1, 28, NOW(), NOW()),
  (103, 1, '有机时令蔬菜礼盒',   '蔬菜', 29.90, '盒',  80, '', '当日采摘，冷链配送，六种时令蔬菜。',   '广西桂林', 1, 15, NOW(), NOW());

-- ---------------------------------------------------------------------------
-- 4. 采购需求与农户报价（status: 0进行中 1已匹配 2已关闭）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO purchase_demand
  (demand_id, buyer_id, category, quantity, unit, price, region, deadline, description, status, create_time) VALUES
  (101, 102, '水稻', 5000.00, '公斤', 3.20, '广西桂林', DATE_ADD(CURDATE(), INTERVAL 30 DAY), '需当季早稻米，要求干燥度达标并提供产地证明。', 0, NOW()),
  (102, 102, '柑橘', 2000.00, '公斤', 4.50, '广西桂林', DATE_ADD(CURDATE(), INTERVAL 20 DAY), '砂糖橘统货，果径 45mm 以上，可分批交付。',     0, NOW());

INSERT IGNORE INTO purchase_response
  (response_id, demand_id, farmer_id, goods_id, price, quantity, note, status, create_time) VALUES
  (101, 101, 1, 101, 3.10, 6000.00, '灵川产地直供，可按批次交付，支持现场验货。', 0, NOW());

-- ---------------------------------------------------------------------------
-- 5. 专家问答（问题 102 已有一条专家回复 + 一条追问）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO question
  (question_id, asker_id, title, content, images, expert_id, status, answer_count, create_time, update_time) VALUES
  (101, 1, '水稻分蘖期叶片发黄是什么原因？', '移栽后 20 天，田块出现叶片发黄、分蘖偏少，目前浅水灌溉，请问是缺氮还是根系问题？', NULL, 1, 0, 0, NOW(), NOW()),
  (102, 1, '柑橘溃疡病绿色防治怎么做？',     '果园近年出现溃疡病斑，希望了解低农药残留的综合防治方案。',                       NULL, 3, 1, 2, NOW(), NOW());

INSERT IGNORE INTO answer
  (answer_id, question_id, responder_id, content, parent_id, is_expert, create_time) VALUES
  (101, 102, 104, '建议先清园剪除病枝并集中销毁，萌芽期喷施铜制剂，配合防风林减少伤口侵染。', NULL, 1, NOW()),
  (102, 102,   1, '铜制剂在幼果期使用会不会产生药害？',                                     101, 0, DATE_ADD(NOW(), INTERVAL 1 HOUR));

-- ---------------------------------------------------------------------------
-- 6. 专家预约（一条待确认、一条已确认）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO appointment
  (appointment_id, farmer_id, expert_id, appoint_time, topic, status, create_time) VALUES
  (101, 1, 1, DATE_ADD(NOW(), INTERVAL 2 DAY), '水稻分蘖期田间诊断',   0, NOW()),
  (102, 1, 3, DATE_ADD(NOW(), INTERVAL 5 DAY), '柑橘溃疡病防治方案',   1, NOW());

-- ---------------------------------------------------------------------------
-- 7. 融资申请（101 待审核 → 审核页；102 已通过 → 放款页；103 待评估 → 匹配页）
--    status: 0待评估 1待匹配 2待审核 3已通过 4已驳回 5已放款 6已撤回 7已结清
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO finance_apply
  (apply_id, farmer_id, amount, purpose, term, repay_source, group_id, credit_score, credit_limit, status, submit_time, update_time) VALUES
  (101, 1, 50000.00, '早稻种植农资采购',   12, '秋收后稻谷销售回款', NULL, 78.00, 46800.00, 2, NOW(), NOW()),
  (102, 1, 30000.00, '果园滴灌设施改造',   12, '砂糖橘销售回款',     NULL, 82.00, 29520.00, 3, NOW(), NOW()),
  (103, 1, 20000.00, '蔬菜大棚扩建',        6, '蔬菜订单销售回款',   NULL,  NULL,     NULL, 0, NOW(), NOW());

INSERT IGNORE INTO finance_material
  (material_id, apply_id, type, file_name, file_url, upload_time) VALUES
  (101, 101, 1, '身份证扫描件', '/demo/finance/id_card.pdf',         NOW()),
  (102, 101, 4, '银行流水',     '/demo/finance/bank_statement.pdf',  NOW()),
  (103, 102, 2, '经营证明',     '/demo/finance/business_license.pdf', NOW());

-- ---------------------------------------------------------------------------
-- 8. 商城订单与购物车（供买家订单、卖家订单管理、订单统计、销售统计展示）
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO shop_order
  (order_id, order_no, buyer_id, seller_id, total_amount, pay_amount, address, status,
   pay_time, accept_time, ship_time, finish_time, logistics_company, tracking_no, create_time) VALUES
  (101, 'RXTDEMO0001', 102, 1, 76.00, 76.00, '广西桂林市灵川县大圩镇供销社', 4,
   DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY),
   DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY),
   '平台物流', 'RXT20260001', DATE_SUB(NOW(), INTERVAL 6 DAY)),
  (102, 'RXTDEMO0002', 102, 1, 45.00, NULL,  '广西桂林市灵川县大圩镇供销社', 0,
   NULL, NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT IGNORE INTO order_item
  (item_id, order_id, goods_id, goods_name, price, quantity, subtotal) VALUES
  (101, 101, 101, '灵川优质早稻米 5kg', 38.00, 2, 76.00),
  (102, 102, 102, '大圩砂糖橘 10斤装', 45.00, 1, 45.00);

INSERT IGNORE INTO cart (cart_id, buyer_id, goods_id, quantity, create_time, update_time) VALUES
  (101, 102, 103, 2, NOW(), NOW());

-- ---------------------------------------------------------------------------
-- 9. 公告与知识文章
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO notice (notice_id, admin_id, title, content, status, publish_time, update_time) VALUES
  (101, 101, '平台功能更新：融资审核与放款管理上线', '投资方可在「融资审核」完成决策，并在「放款管理」登记放款、查看还款计划。', 1, NOW(), NOW()),
  (102, 101, '关于完善实名认证的提醒',               '提交融资申请前请先完成实名认证，可提高信用评分与授信额度。',               1, NOW(), NOW());

INSERT IGNORE INTO knowledge_article
  (article_id, author_id, title, category, content, view_count, status, publish_time, update_time) VALUES
  (101, 101, '大圩镇砂糖橘采后保鲜要点', '采后处理', '适时采收、预冷分级、通风包装与冷链运输可显著降低采后损耗。', 128, 1, NOW(), NOW()),
  (102, 101, '早稻分蘖期水肥管理',       '种植技术', '浅水促蘖、适时晒田，注意氮磷钾配比与病虫害监测。',           96, 1, NOW(), NOW());

-- 说明：match_group / audit_record / loan_order / repayment_plan 有意留空，
-- 便于在页面上完整演示「授信评估 → 组建联合组 → 审核决策 → 放款登记 → 生成还款计划」流程。
