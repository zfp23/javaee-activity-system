-- =============================================================
-- 校园讲座/活动报名系统 数据库初始化脚本
-- MySQL 8.0+
-- 包含：建库、建表（含外键）、测试数据、管理员/普通用户账号（BCrypt 加密）
-- =============================================================

DROP DATABASE IF EXISTS campus_activity;
CREATE DATABASE campus_activity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_activity;

-- -------------------------------------------------------------
-- 1. 用户表 user
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名（登录账号）',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 加密）',
    `nickname`    VARCHAR(50)  NOT NULL COMMENT '昵称',
    `role`        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色：0=普通用户 1=管理员',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像文件路径',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0=禁用 1=正常',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -------------------------------------------------------------
-- 2. 活动分类表 category
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`        VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动分类表';

-- -------------------------------------------------------------
-- 3. 地点表 location
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `location`;
CREATE TABLE `location` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '地点ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '地点名称',
    `building`    VARCHAR(100) DEFAULT NULL COMMENT '所在楼栋',
    `capacity`    INT          DEFAULT NULL COMMENT '可容纳人数',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '地点描述',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动地点表';

-- -------------------------------------------------------------
-- 4. 活动表 activity
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `title`        VARCHAR(100) NOT NULL COMMENT '活动标题',
    `category_id`  BIGINT       NOT NULL COMMENT '所属分类ID',
    `cover`        VARCHAR(255) DEFAULT NULL COMMENT '封面海报图片路径',
    `location`     VARCHAR(100) NOT NULL COMMENT '活动地点',
    `start_time`   DATETIME     NOT NULL COMMENT '开始时间',
    `end_time`     DATETIME     NOT NULL COMMENT '结束时间',
    `signup_deadline` DATETIME  NOT NULL COMMENT '报名截止时间',
    `capacity`     INT          NOT NULL DEFAULT 100 COMMENT '报名人数上限',
    `signup_count` INT          NOT NULL DEFAULT 0 COMMENT '已报名人数',
    `signup_code`  VARCHAR(20)  DEFAULT NULL COMMENT '签到码',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0=下架 1=上架',
    `description`  TEXT COMMENT '活动详情描述',
    `create_user`  BIGINT       NOT NULL COMMENT '发布人（管理员）ID',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_activity_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
    CONSTRAINT `fk_activity_user` FOREIGN KEY (`create_user`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动表';

-- -------------------------------------------------------------
-- 5. 报名表 signup
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `signup`;
CREATE TABLE `signup` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '报名ID',
    `activity_id` BIGINT   NOT NULL COMMENT '活动ID',
    `user_id`     BIGINT   NOT NULL COMMENT '报名用户ID',
    `status`      TINYINT  NOT NULL DEFAULT 0 COMMENT '状态：0=待审核 1=已通过 2=已取消 3=已拒绝',
    `remark`      VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
    KEY `idx_user` (`user_id`),
    CONSTRAINT `fk_signup_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_signup_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '报名表';

-- -------------------------------------------------------------
-- 6. 签到表 checkin
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `checkin`;
CREATE TABLE `checkin` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '签到ID',
    `signup_id`   BIGINT   NOT NULL COMMENT '报名记录ID',
    `activity_id` BIGINT   NOT NULL COMMENT '活动ID',
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `code`        VARCHAR(20) NOT NULL COMMENT '签到码',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_signup` (`signup_id`),
    KEY `idx_activity` (`activity_id`),
    CONSTRAINT `fk_checkin_signup` FOREIGN KEY (`signup_id`) REFERENCES `signup` (`id`),
    CONSTRAINT `fk_checkin_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_checkin_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '签到表';

-- -------------------------------------------------------------
-- 7. 活动附件表 attachment
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `attachment`;
CREATE TABLE `attachment` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '附件ID',
    `activity_id` BIGINT       NOT NULL COMMENT '所属活动ID',
    `name`        VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `url`         VARCHAR(255) NOT NULL COMMENT '文件访问路径',
    `size`        BIGINT       DEFAULT NULL COMMENT '文件大小（字节）',
    `upload_user` BIGINT       NOT NULL COMMENT '上传人ID',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (`id`),
    KEY `idx_activity` (`activity_id`),
    CONSTRAINT `fk_attachment_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`),
    CONSTRAINT `fk_attachment_user` FOREIGN KEY (`upload_user`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动附件表';

-- =============================================================
-- 测试数据
-- 密码均为 BCrypt 加密后的哈希值（由 BCryptPasswordEncoder 真实生成）
--   管理员账号：admin / admin123   （role=1）
--   普通账号：  zhangsan / 123456  （role=0）
--   普通账号：  lisi / 123456      （role=0）
-- =============================================================

INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `phone`, `email`) VALUES
('admin',    '$2a$10$9krdWBic6VBL6ad/ZG63gOzI27H9M7T0ipAkvOYsvo4RF2wweQi1q', '系统管理员', 1, '13800000000', 'admin@pxxy.edu.cn'),
('zhangsan', '$2a$10$hzNRcXjnnZjakunlDnamhOcotJxrb5rGjdYVTJ45XYHUoCvTVg5s.', '张三',      0, '13800000001', 'zhangsan@student.pxxy.edu.cn'),
('lisi',     '$2a$10$hzNRcXjnnZjakunlDnamhOcotJxrb5rGjdYVTJ45XYHUoCvTVg5s.', '李四',      0, '13800000002', 'lisi@student.pxxy.edu.cn');

INSERT INTO `category` (`name`, `description`, `sort`) VALUES
('学术讲座', '各类学术报告、专题讲座', 1),
('文体活动', '文艺演出、体育赛事', 2),
('社团活动', '学生社团组织的活动', 3),
('志愿公益', '志愿服务、公益活动', 4);

INSERT INTO `location` (`name`, `building`, `capacity`, `description`) VALUES
('博学楼A101', '博学楼', 200, '标准多媒体教室'),
('大学生活动中心', '活动中心', 500, '大型活动场地'),
('图书馆报告厅', '图书馆', 300, '学术报告专用'),
('校园东区绿化带', '东区', 100, '户外活动场地'),
('体育馆', '体育中心', 1000, '大型文体活动场地');

INSERT INTO `activity` (`title`, `category_id`, `cover`, `location`, `start_time`, `end_time`, `signup_deadline`, `capacity`, `signup_count`, `signup_code`, `status`, `description`, `create_user`) VALUES
('人工智能前沿技术讲座', 1, '/upload/cover/20261218/ai_lecture.jpg',      '博学楼A101', '2026-12-20 14:00:00', '2026-12-20 16:00:00', '2026-12-19 23:59:59', 200, 2, '888888', 1, '邀请知名教授分享AI前沿技术。', 1),
('校园歌手大赛',         2, '/upload/cover/20261218/singer_contest.jpg',  '大学生活动中心', '2026-12-25 19:00:00', '2026-12-25 21:30:00', '2026-12-24 23:59:59', 500, 1, '666666', 1, '年度校园歌手大赛总决赛。', 1),
('环保志愿植树活动',     4, '/upload/cover/20261218/tree_planting.jpg',   '校园东区绿化带', '2026-12-28 09:00:00', '2026-12-28 12:00:00', '2026-12-27 18:00:00', 100, 0, '123456', 1, '组织学生参与校园绿化植树。', 1);

-- 扩充活动数据（id 4~12，四类活动各 3 条，含封面图路径，使列表页铺满展示）
INSERT INTO `activity` (`id`, `title`, `category_id`, `cover`, `location`, `start_time`, `end_time`, `signup_deadline`, `capacity`, `signup_count`, `signup_code`, `status`, `description`, `create_user`) VALUES
(4,  '考研数学高分备考经验分享会',           1, '/upload/cover/20261220/kaoyan_math.jpg',     '图书馆报告厅',   '2026-12-21 19:00:00', '2026-12-21 21:00:00', '2026-12-21 12:00:00', 300,  86,  '305721', 1, '邀请数学学院考研数学高分学长学姐分享备考规划、复习方法与真题技巧，帮助同学们高效备战考研。', 1),
(5,  '大学生职业生涯规划与就业指导讲座',     1, '/upload/cover/20261220/career_guide.jpg',    '博学楼A101',     '2026-12-22 14:00:00', '2026-12-22 16:00:00', '2026-12-22 09:00:00', 200,  54,  '648210', 1, '就业指导中心老师解读就业形势，讲解职业规划方法、简历撰写与面试技巧，助力同学们明确职业方向。', 1),
(6,  '校园篮球联赛',                         2, '/upload/cover/20261220/basketball_league.jpg', '体育馆',       '2026-12-23 15:00:00', '2026-12-23 17:30:00', '2026-12-22 20:00:00', 1000, 213, '912465', 1, '各学院篮球队同场竞技、激烈对决，欢迎同学们到场观赛助威，为青春喝彩。', 1),
(7,  '冬季校园马拉松',                       2, '/upload/cover/20261220/winter_marathon.jpg', '校园环湖跑道',   '2026-12-26 09:00:00', '2026-12-26 12:00:00', '2026-12-25 18:00:00', 500,  128, '583049', 1, '冬日暖阳下环校园奔跑，设 5 公里健康跑与 10 公里挑战组，完赛颁发纪念奖牌。', 1),
(8,  '书法协会招新笔会',                     3, '/upload/cover/20261220/calligraphy.jpg',     '大学生活动中心', '2026-12-22 19:00:00', '2026-12-22 21:00:00', '2026-12-22 15:00:00', 200,  42,  '274613', 1, '书法协会现场展示毛笔书法、篆刻与水墨画，欢迎热爱传统文化的同学加入。', 1),
(9,  '吉他社草坪音乐分享会',                 3, '/upload/cover/20261220/guitar_music.jpg',    '大学生活动中心', '2026-12-23 19:30:00', '2026-12-23 21:30:00', '2026-12-23 12:00:00', 300,  67,  '760385', 1, '吉他社成员弹唱校园民谣与经典曲目，分享器乐学习心得，一起感受音乐的魅力。', 1),
(10, '外语角英语交流活动',                   3, '/upload/cover/20261220/english_corner.jpg',  '图书馆报告厅',   '2026-12-24 19:00:00', '2026-12-24 21:00:00', '2026-12-24 12:00:00', 300,  35,  '429158', 1, '围绕校园生活、文化差异等话题开展英语口语交流，提升口语表达能力。', 1),
(11, '爱心敬老院志愿服务',                   4, '/upload/cover/20261220/nursing_home.jpg',    '校外敬老院',     '2026-12-27 09:00:00', '2026-12-27 11:30:00', '2026-12-26 18:00:00', 80,   18,  '893527', 1, '走进敬老院陪伴老人聊天、表演节目、协助整理内务，传递温暖与关爱。', 1),
(12, '图书馆图书漂流活动',                   4, '/upload/cover/20261220/book_drift.jpg',      '图书馆大厅',     '2026-12-25 14:00:00', '2026-12-25 17:00:00', '2026-12-24 18:00:00', 200,  73,  '156840', 1, '捐赠闲置好书、交换阅读心得，让书籍在校园里流动起来。', 1);

INSERT INTO `signup` (`activity_id`, `user_id`, `status`) VALUES
(1, 2, 1),
(1, 3, 1),
(2, 2, 1);

INSERT INTO `checkin` (`signup_id`, `activity_id`, `user_id`, `code`) VALUES
(1, 1, 2, '888888');
