-- 融销通演示数据（可选执行）。用户账号请通过 /api/auth/register 注册，
-- 密码由 BCrypt 加密存储，不在 SQL 中写入明文哈希。
USE rongxiaotong;

INSERT INTO notice (admin_id, title, content, status, publish_time, update_time) VALUES
  (1, '欢迎使用融销通', '融资 + 销售 + 农技一体化数字农业平台已上线。', 1, NOW(), NOW()),
  (1, '融资申请指引', '请完成实名认证后再提交融资申请，资料需清晰可辨。', 1, NOW(), NOW());

INSERT INTO knowledge_article (author_id, title, category, content, view_count, status, publish_time, update_time) VALUES
  (1, '水稻分蘖期田间管理要点', '种植技术', '分蘖期以浅水促蘖、适时晒田为主，注意氮磷钾配比。', 0, 1, NOW(), NOW()),
  (1, '农产品采后保鲜与运输', '采后处理', '预冷、分级、包装与冷链运输是降低损耗的关键环节。', 0, 1, NOW(), NOW());
