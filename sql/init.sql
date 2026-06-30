-- ================================================================
-- ===== 春藤笔记（IvyNotes）数据库初始化脚本 =====
-- ===== 版本: 1.0
-- ===== 数据库: MySQL 8.0+
-- ===== 字符集: utf8mb4 / utf8mb4_unicode_ci
-- ===== 包含: 10 张业务表 + 索引 + 约束 + 95 条初始数据
-- ===== MyBatis-Plus 逻辑删除字段统一使用 status
-- ===== 评论表采用 parent_id 实现树形结构
-- ================================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS chunteng
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE chunteng;


-- ================================================================
-- 第 1 张表: 系统角色表 (sys_role)
-- 说明: 定义系统角色，当前支持 ADMIN / TEACHER / STUDENT
-- MyBatis-Plus: 角色为字典数据，不做逻辑删除
-- ================================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_code   VARCHAR(32)  NOT NULL COMMENT '角色编码: ADMIN/TEACHER/STUDENT',
    role_name   VARCHAR(32)  NOT NULL COMMENT '角色名称',
    description VARCHAR(128) DEFAULT '' COMMENT '角色描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';


-- ================================================================
-- 第 2 张表: 系统用户表 (sys_user)
-- 说明: 核心用户表，支持学生/教师/管理员三种角色
-- MyBatis-Plus: status 字段作为逻辑删除（0=已删除, 1=正常, 2=禁用）
-- 安全: 密码必须经 BCrypt 加密存储
-- ================================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(32)  NOT NULL COMMENT '用户名/学号/工号',
    password    VARCHAR(128) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name   VARCHAR(32)  NOT NULL COMMENT '真实姓名',
    phone       VARCHAR(16)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(64)  DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    gender      TINYINT      DEFAULT 0 COMMENT '性别: 0未知 1男 2女',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '逻辑删除/状态: 0已删除 1正常 2禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    INDEX idx_phone (phone),
    INDEX idx_status (status),
    INDEX idx_real_name (real_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';


-- ================================================================
-- 第 3 张表: 用户-角色关联表 (sys_user_role)
-- 说明: 多对多关联，一个用户可有多个角色
-- MyBatis-Plus: 关联表不做逻辑删除，直接物理删除
-- ================================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id          BIGINT   AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    role_id     BIGINT   NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联表';


-- ================================================================
-- 第 4 张表: 系统权限表 (sys_permission)
-- 说明: 定义细粒度权限项，格式为 资源:操作 (如 note:delete)
-- MyBatis-Plus: 权限为字典数据，不做逻辑删除
-- ================================================================
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
    perm_code   VARCHAR(64)  NOT NULL COMMENT '权限编码: note:delete 等',
    perm_name   VARCHAR(64)  NOT NULL COMMENT '权限名称',
    description VARCHAR(128) DEFAULT '' COMMENT '权限描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_perm_code (perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统权限表';


-- ================================================================
-- 第 5 张表: 角色-权限关联表 (sys_role_permission)
-- 说明: 多对多关联，定义每个角色拥有的权限集合
-- MyBatis-Plus: 关联表不做逻辑删除
-- ================================================================
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id            BIGINT   AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    role_id       BIGINT   NOT NULL COMMENT '角色ID',
    permission_id BIGINT   NOT NULL COMMENT '权限ID',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_perm (role_id, permission_id),
    INDEX idx_role_id (role_id),
    INDEX idx_perm_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色-权限关联表';


-- ================================================================
-- 第 6 张表: 班级表 (class_info)
-- 说明: 教师创建班级，生成邀请码，学生通过邀请码加入
-- MyBatis-Plus: status 作为逻辑删除字段（0=已删除, 1=正常）
-- ================================================================
DROP TABLE IF EXISTS class_info;
CREATE TABLE class_info (
    id            BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    name          VARCHAR(64)  NOT NULL COMMENT '班级名称',
    grade         VARCHAR(16)  DEFAULT NULL COMMENT '年级: 2022/2023/2024',
    major         VARCHAR(64)  DEFAULT NULL COMMENT '专业名称',
    teacher_id    BIGINT       NOT NULL COMMENT '班主任ID(关联sys_user)',
    invite_code   VARCHAR(32)  NOT NULL COMMENT '班级邀请码',
    student_count INT          NOT NULL DEFAULT 0 COMMENT '学生人数(冗余字段)',
    description   VARCHAR(255) DEFAULT '' COMMENT '班级简介',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '逻辑删除: 0已删除 1正常',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_invite_code (invite_code),
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_grade (grade),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级信息表';


-- ================================================================
-- 第 7 张表: 用户-班级关联表 (user_class)
-- 说明: 学生加入班级的多对多关联
-- MyBatis-Plus: 关联表不做逻辑删除
-- ================================================================
DROP TABLE IF EXISTS user_class;
CREATE TABLE user_class (
    id          BIGINT   AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    user_id     BIGINT   NOT NULL COMMENT '学生ID',
    class_id    BIGINT   NOT NULL COMMENT '班级ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    UNIQUE KEY uk_user_class (user_id, class_id),
    INDEX idx_user_id (user_id),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-班级关联表';


-- ================================================================
-- 第 8 张表: 笔记/干货表 (note)
-- 说明: 支持学生笔记 (STUDENT) 和教师干货 (TEACHER)
-- MyBatis-Plus: status 作为逻辑删除（0=已删除, 1=正常, 2=草稿）
-- 全文索引: title + content 支持关键词搜索
-- ================================================================
DROP TABLE IF EXISTS note;
CREATE TABLE note (
    id            BIGINT        AUTO_INCREMENT PRIMARY KEY COMMENT '笔记ID',
    title         VARCHAR(128)  NOT NULL COMMENT '标题',
    content       MEDIUMTEXT    NOT NULL COMMENT '内容(富文本HTML)',
    summary       VARCHAR(255)  DEFAULT '' COMMENT '摘要(卡片展示用)',
    type          VARCHAR(16)   NOT NULL DEFAULT 'STUDENT' COMMENT '类型: STUDENT学生笔记 / TEACHER教师干货',
    subject       VARCHAR(32)   DEFAULT NULL COMMENT '学科分类: cs/math/eng/other',
    tags          VARCHAR(512)  DEFAULT '' COMMENT '标签(JSON数组字符串)',
    cover         VARCHAR(255)  DEFAULT NULL COMMENT '封面图URL',
    user_id       BIGINT        NOT NULL COMMENT '作者ID(关联sys_user)',
    class_id      BIGINT        DEFAULT NULL COMMENT '所属班级ID(关联class_info)',
    is_public     TINYINT       NOT NULL DEFAULT 1 COMMENT '是否公开: 0仅班级可见 1广场公开',
    star_count    INT           NOT NULL DEFAULT 0 COMMENT '收藏数(冗余)',
    comment_count INT           NOT NULL DEFAULT 0 COMMENT '评论数(冗余)',
    view_count    INT           NOT NULL DEFAULT 0 COMMENT '浏览量',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '逻辑删除: 0已删除 1正常 2草稿',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_subject (subject),
    INDEX idx_class_id (class_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    INDEX idx_hot (star_count DESC, view_count DESC),
    FULLTEXT INDEX ft_title_content (title, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='笔记/干货表';


-- ================================================================
-- 第 9 张表: 评论表 (comment)
-- 说明: 树形评论结构，parent_id 指向父评论实现嵌套回复
--        reply_to_user_id 记录被回复用户（支持多层嵌套时精确@）
-- MyBatis-Plus: status 作为逻辑删除（0=已删除, 1=正常）
-- ================================================================
DROP TABLE IF EXISTS comment;
CREATE TABLE comment (
    id               BIGINT    AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    note_id          BIGINT    NOT NULL COMMENT '所属笔记ID',
    user_id          BIGINT    NOT NULL COMMENT '评论者ID',
    parent_id        BIGINT    DEFAULT NULL COMMENT '父评论ID(NULL=一级评论，非NULL=回复)',
    reply_to_user_id BIGINT    DEFAULT NULL COMMENT '被回复用户ID(二级及以下回复时使用)',
    content          TEXT      NOT NULL COMMENT '评论内容',
    like_count       INT       NOT NULL DEFAULT 0 COMMENT '点赞数',
    status           TINYINT   NOT NULL DEFAULT 1 COMMENT '逻辑删除: 0已删除 1正常',
    create_time      DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    INDEX idx_note_id (note_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status),
    INDEX idx_note_parent (note_id, parent_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表(树形结构)';


-- ================================================================
-- 第 10 张表: 操作日志表 (operation_log)
-- 说明: 记录关键操作审计日志（配合 AOP 切面使用）
--        status 在此表中表示操作结果而非逻辑删除
--        日志表一般不删除，通过分表/归档管理
-- ================================================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作用户ID',
    username    VARCHAR(32)  DEFAULT '' COMMENT '操作用户名(冗余)',
    operation   VARCHAR(128) NOT NULL COMMENT '操作描述',
    method      VARCHAR(255) DEFAULT '' COMMENT '请求方法全限定名',
    params      MEDIUMTEXT   DEFAULT NULL COMMENT '请求参数(JSON)',
    ip          VARCHAR(45)  DEFAULT '' COMMENT '请求来源IP',
    duration    BIGINT       DEFAULT 0 COMMENT '执行耗时(毫秒)',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '操作结果: 0失败 1成功',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';


-- ================================================================
-- ==================== 初始数据 (95 条) ====================
-- ================================================================

-- ------------------------------------------------------------
-- 1. 角色数据 (3 条)
-- ------------------------------------------------------------
INSERT INTO sys_role (id, role_code, role_name, description) VALUES
(1, 'ADMIN',   '管理员', '系统超级管理员，拥有全部权限'),
(2, 'TEACHER', '教师',   '教师用户：管理班级、发布干货、查看数据统计'),
(3, 'STUDENT', '学生',   '学生用户：发布笔记、评论互动、收藏笔记');


-- ------------------------------------------------------------
-- 2. 权限数据 (14 条) — 涵盖双端全部功能
-- ------------------------------------------------------------
INSERT INTO sys_permission (id, perm_code, perm_name, description) VALUES
(1,  'user:list',      '用户列表',    '查看所有用户列表'),
(2,  'user:manage',    '用户管理',    '新增/编辑/删除用户'),
(3,  'note:create',    '发布笔记',    '创建笔记或教师干货'),
(4,  'note:edit',      '编辑笔记',    '编辑自己发布的笔记'),
(5,  'note:delete',    '删除笔记',    '删除笔记(管理员或作者本人)'),
(6,  'note:view',      '查看笔记',    '查看笔记详情'),
(7,  'comment:create', '发表评论',    '发表/回复评论'),
(8,  'comment:delete', '删除评论',    '删除评论(管理员或作者本人)'),
(9,  'class:manage',   '班级管理',    '创建/编辑/删除班级'),
(10, 'stats:view',     '查看统计',    '查看数据统计看板'),
(11, 'file:upload',    '文件上传',    '上传图片/文件'),
(12, 'log:view',       '查看日志',    '查看操作日志'),
(13, 'message:send',   '发送消息',    '发送私信/通知'),
(14, 'message:view',   '查看消息',    '查看消息列表');


-- ------------------------------------------------------------
-- 3. 角色-权限关联 (30 条)
-- ------------------------------------------------------------
-- 管理员: 拥有全部 14 项权限
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14);

-- 教师: 用户列表、班级管理、发布/编辑/删除笔记、评论、统计、上传、消息
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2,1),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,9),(2,10),(2,11),(2,13),(2,14);

-- 学生: 发布/编辑笔记、查看、评论、上传、消息
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(3,3),(3,4),(3,6),(3,7),(3,11),(3,13),(3,14);


-- ------------------------------------------------------------
-- 4. 用户数据 (14 条) — 密码均为 123456 的 BCrypt 密文
-- ------------------------------------------------------------
INSERT INTO sys_user (id, username, password, real_name, phone, email, avatar, gender, status) VALUES
-- 管理员
(1,  'admin',      '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员',  '13800000000', 'admin@ivynotes.cn',        NULL,                        1, 1),
-- 教师 (工号 T + 入学年份 + 序号)
(2,  'T2022001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张明远',      '13811111111', 'zhangmy@ivynotes.cn',     '/avatar/teacher_zhang.png',  1, 1),
(3,  'T2023001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王丽华',      '13822222222', 'wanglh@ivynotes.cn',      '/avatar/teacher_wang.png',   2, 1),
(4,  'T2024001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李建国',      '13833333333', 'lijg@ivynotes.cn',        '/avatar/teacher_li.png',     1, 1),
(5,  'T2022002',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵晓燕',      '13812121212', 'zhaoxy@ivynotes.cn',      '/avatar/teacher_zhao.png',   2, 1),
-- 学生 (学号 S + 入学年份 + 序号)
(6,  'S2022001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '林雨桐',      '13844444444', 'linyt@ivynotes.cn',       '/avatar/student_lin.png',    2, 1),
(7,  'S2022002',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈浩然',      '13855555555', 'chenhr@ivynotes.cn',      '/avatar/student_chen.png',   1, 1),
(8,  'S2022003',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王思睿',      '13866666666', 'wangsr@ivynotes.cn',       '/avatar/student_wang.png',   2, 1),
(9,  'S2022004',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '黄雨萱',      '13814141414', 'huangyx@ivynotes.cn',     '/avatar/student_huang.png',  2, 1),
(10, 'S2023001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘子轩',      '13877777777', 'liuzx@ivynotes.cn',       '/avatar/student_liu.png',    1, 1),
(11, 'S2023002',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周若涵',      '13888888888', 'zhourh@ivynotes.cn',      '/avatar/student_zhou.png',   2, 1),
(12, 'S2023003',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵一鸣',      '13899999999', 'zhaoym@ivynotes.cn',      '/avatar/student_zhao.png',   1, 1),
(13, 'S2024001',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '吴晨曦',      '13900000000', 'wucx@ivynotes.cn',        '/avatar/student_wu.png',     2, 1),
(14, 'S2024002',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙浩宇',      '13911111111', 'sunhy@ivynotes.cn',       '/avatar/student_sun.png',    1, 1);


-- ------------------------------------------------------------
-- 5. 用户-角色关联 (14 条)
-- ------------------------------------------------------------
INSERT INTO sys_user_role (id, user_id, role_id) VALUES
(1, 1, 1),   -- admin → 管理员
(2, 2, 2),   -- 张明远 → 教师
(3, 3, 2),   -- 王丽华 → 教师
(4, 4, 2),   -- 李建国 → 教师
(5, 5, 2),   -- 赵晓燕 → 教师
(6, 6, 3),   -- 林雨桐 → 学生
(7, 7, 3),   -- 陈浩然 → 学生
(8, 8, 3),   -- 王思睿 → 学生
(9, 9, 3),   -- 黄雨萱 → 学生
(10, 10, 3), -- 刘子轩 → 学生
(11, 11, 3), -- 周若涵 → 学生
(12, 12, 3), -- 赵一鸣 → 学生
(13, 13, 3), -- 吴晨曦 → 学生
(14, 14, 3); -- 孙浩宇 → 学生


-- ------------------------------------------------------------
-- 6. 班级数据 (6 条)
-- ------------------------------------------------------------
INSERT INTO class_info (id, name, grade, major, teacher_id, invite_code, student_count, description, status) VALUES
(1, '2022级计算机科学与技术1班', '2022', '计算机科学与技术', 2, 'CS2022-CLASS1', 4,
    '张老师带领的计算机核心课程班级，主攻数据结构和算法', 1),
(2, '2023级计算机科学与技术1班', '2023', '计算机科学与技术', 3, 'CS2023-CLASS1', 3,
    '王老师带领的大二班级，当前学习操作系统和计算机网络', 1),
(3, '2022级软件工程卓越班',     '2022', '软件工程',         2, 'SE2022-ELITE',  1,
    '张老师兼任的软件工程方向班级，主打实战项目开发', 1),
(4, '2022级英语专业1班',         '2022', '英语',             4, 'ENG2022-CLASS1', 1,
    '李老师带领的英语专业班，侧重学术英语和写作', 1),
(5, '2023级大数据技术1班',       '2023', '数据科学与大数据技术', 3, 'DS2023-CLASS1',   0,
    '王老师的新开班级，聚焦大数据分析和机器学习', 1),
(6, '2024级计算机科学与技术1班', '2024', '计算机科学与技术', 5, 'CS2024-CLASS1', 2,
    '赵老师的新生班级，大一入门导学', 1);


-- ------------------------------------------------------------
-- 7. 用户-班级关联 (12 条)
-- ------------------------------------------------------------
INSERT INTO user_class (id, user_id, class_id) VALUES
(1,  6, 1),   -- 林雨桐 → CS2022-1班
(2,  7, 1),   -- 陈浩然 → CS2022-1班
(3,  8, 1),   -- 王思睿 → CS2022-1班
(4,  9, 1),   -- 黄雨萱 → CS2022-1班
(5,  10, 2),  -- 刘子轩 → CS2023-1班
(6,  11, 2),  -- 周若涵 → CS2023-1班
(7,  12, 2),  -- 赵一鸣 → CS2023-1班
(8,  7, 3),   -- 陈浩然 → 软件工程卓越班 (同时修两方向)
(9,  11, 4),  -- 周若涵 → 英语1班 (辅修)
(10, 13, 6),  -- 吴晨曦 → CS2024-1班
(11, 14, 6),  -- 孙浩宇 → CS2024-1班
(12, 10, 5);  -- 刘子轩 → 大数据1班 (辅修)

-- ------------------------------------------------------------
-- 8. 笔记/干货数据 (18 条)
-- ------------------------------------------------------------
INSERT INTO note (id, title, content, summary, type, subject, tags, cover, user_id, class_id, is_public, star_count, comment_count, view_count, status, create_time) VALUES

-- ===== 教师干货 (6 条) =====
(1, 'Java 面试八股文核心总结',
   '<h2>一、JVM 内存模型</h2><p>堆（Heap）、栈（Stack）、方法区（Method Area）、程序计数器（PC Register）、本地方法栈（Native Method Stack）。其中堆和方法区是线程共享的，其他是线程私有的。</p><h2>二、GC 垃圾回收</h2><p>标记-清除（Mark-Sweep）、复制算法（Copying）、标记-整理（Mark-Compact）、分代收集（Generational Collection）。CMS 和 G1 是生产环境最常用的两种收集器。</p><h2>三、并发编程</h2><p>synchronized 锁升级过程：无锁 → 偏向锁 → 轻量级锁 → 重量级锁。volatile 保证可见性和有序性，但不保证原子性。</p>',
   '涵盖 JVM 内存模型、GC 回收机制、并发编程核心概念的面试冲刺笔记',
   'TEACHER', 'cs', '["面试","Java","JVM"]', '/covers/java-interview.png', 2, 1, 1, 215, 22, 1680, 1, '2026-06-07 10:00:00'),

(2, '高等数学期末复习大纲',
   '<h2>一、极限与连续</h2><p>两个重要极限公式、等价无穷小替换、间断点分类。</p><h2>二、导数与微分</h2><p>求导法则（四则运算法则、链式法则、隐函数求导）、高阶导数、微分中值定理。</p><h2>三、不定积分与定积分</h2><p>换元积分法、分部积分法、牛顿-莱布尼茨公式。</p>',
   '微积分核心公式推导及历年期末易错题型归纳，建议结合错题本复习',
   'TEACHER', 'math', '["期末","高数","微积分"]', '/covers/math-review.png', 2, 1, 1, 132, 12, 920, 1, '2026-06-03 14:30:00'),

(3, '大学英语四级作文高分模板',
   '<h2>一、议论文三段式</h2><p>开头：In recent years, ... has aroused wide concern. 中间：There are several reasons accounting for this phenomenon. 结尾：From my perspective, ... </p><h2>二、图表作文</h2><p>As is vividly shown in the chart, ... The figure reveals that ... </p>',
   '整理了近五年真题中最高频的作文句型和模板，考前一周背诵效果最佳',
   'TEACHER', 'eng', '["四级","作文","模板"]', '/covers/cet4-writing.png', 4, 4, 1, 98, 8, 760, 1, '2026-05-15 10:00:00'),

(4, 'Vue 3 + TypeScript 实战指南',
   '<h2>一、Composition API 核心</h2><p>ref/reactive 响应式原理基于 Proxy，比 Vue 2 的 Object.defineProperty 更强大。watchEffect 自动追踪依赖。</p><h2>二、script setup 语法糖</h2><p>defineProps / defineEmits / defineExpose 是编译器宏，无需手动导入。</p>',
   '从入门到进阶的 Vue 3 实战教程，含完整项目示例代码',
   'TEACHER', 'cs', '["前端","Vue3","TypeScript"]', '/covers/vue3-guide.png', 3, 2, 1, 176, 14, 1150, 1, '2026-05-10 16:00:00'),

(5, '线性代数复习指南',
   '<h2>一、矩阵运算</h2><p>矩阵加法、乘法、转置、逆矩阵的求解方法（伴随矩阵法、初等变换法）。</p><h2>二、特征值与特征向量</h2><p>|A - λE| = 0 求特征值，代入求特征向量。相似对角化的条件：n 个线性无关的特征向量。</p>',
   '矩阵运算、特征值与特征向量、二次型核心知识点总结',
   'TEACHER', 'math', '["线性代数","矩阵","期末"]', '/covers/linear-algebra.png', 3, 2, 1, 87, 5, 540, 1, '2026-06-01 11:00:00'),

(6, '考研英语阅读理解突破',
   '<h2>一、长难句分析方法</h2><p>找主干（主谓宾）、定修饰（定状补）、拆从句（定从/状从/名从）。</p><h2>二、六大题型</h2><p>主旨题、细节题、推断题、词义题、态度题、例证题——每种题型都有对应的解题步骤。</p>',
   '长难句分析方法、六大阅读题型解析、高频词汇归纳',
   'TEACHER', 'eng', '["考研","英语","阅读"]', '/covers/postgrad-english.png', 5, 6, 1, 65, 3, 480, 1, '2026-05-20 08:00:00'),

-- ===== 学生笔记 (12 条) =====
(7, '前端实战：高颜值随身便签 App',
   '<h2>功能特性</h2><ul><li>支持数据持久化与增删改查</li><li>优化滚动条样式和响应式布局</li><li>支持标签分类和颜色标记</li></ul><h2>技术栈</h2><p>Vue 3 + Pinia + localStorage，纯前端实现，适合零基础学习。</p>',
   '支持增删改查的便签应用，优化了响应式布局和滚动条样式',
   'STUDENT', 'cs', '["前端","Vue","项目实战"]', '/covers/memo-app.png', 6, 1, 1, 356, 15, 2480, 1, '2026-06-08 20:00:00'),

(8, '线性代数的几何直觉',
   '<p>矩阵乘法不是死记硬背的规则——它是一种线性变换。想象向量在空间中的旋转、缩放、投影。理解这一点后，行列式的几何意义（面积/体积缩放比）、特征向量的几何意义（变换后方向不变的向量）都变得直观。</p>',
   '从向量空间角度重新理解矩阵乘法，打破死记硬背公式的学习误区',
   'STUDENT', 'math', '["线性代数","几何","直觉理解"]', '/covers/linear-geo.png', 6, 1, 1, 182, 7, 980, 1, '2026-06-03 22:00:00'),

(9, 'C语言指针图解大全',
   '<p>指针是 C 语言的灵魂。用图解方式深入讲解：一级指针（int *p）、二级指针（int **pp）、指针与数组（int arr[] vs int *p）、函数指针（int (*func)(int, int)）、指针与字符串。</p>',
   '用图解方式深入讲解指针运算、多级指针及函数指针，配合代码示例',
   'STUDENT', 'cs', '["C语言","指针","图解"]', '/covers/c-pointer.png', 8, 1, 1, 262, 9, 1520, 1, '2026-06-05 15:00:00'),

(10, '六级听力高频词汇整理',
   '<h2>场景一：校园场景</h2><p>seminar 研讨会、thesis 论文、transcript 成绩单、tuition 学费、scholarship 奖学金</p><h2>场景二：求职面试</h2><p>internship 实习、resume 简历、qualification 资质、probation 试用期</p>',
   '按场景分类整理近五年真题最高频听力词汇，附带真题例句',
   'STUDENT', 'eng', '["六级","听力","词汇"]', '/covers/cet6-listening.png', 7, 1, 1, 195, 5, 890, 1, '2026-06-06 18:00:00'),

(11, '考研政治时间线梳理',
   '<h2>1840-1919 旧民主主义革命时期</h2><p>鸦片战争 → 太平天国 → 洋务运动 → 戊戌变法 → 辛亥革命</p><h2>1919-1949 新民主主义革命时期</h2><p>五四运动 → 中共成立 → 北伐 → 土地革命 → 抗日战争 → 解放战争</p>',
   '马原+毛中特+史纲+思修四科时间轴梳理，便于横向对比记忆',
   'STUDENT', 'other', '["考研","政治","时间线"]', '/covers/politics-timeline.png', 6, 1, 1, 126, 4, 700, 1, '2026-05-25 10:00:00'),

(12, 'Python 爬虫从入门到实战',
   '<h2>一、requests + BeautifulSoup</h2><p>发送 HTTP 请求 → 解析 HTML DOM → 提取数据。注意设置 User-Agent 模拟浏览器。</p><h2>二、Scrapy 框架</h2><p>Spider → Item → Pipeline 的流水线架构，适合大规模数据采集。</p>',
   'requests + BeautifulSoup + Scrapy 框架实操教程，附带反爬策略讲解',
   'STUDENT', 'cs', '["Python","爬虫","实战"]', '/covers/python-spider.png', 10, 2, 1, 148, 6, 810, 1, '2026-06-09 09:00:00'),

(13, '数据结构和算法速查手册',
   '<h2>排序算法复杂度</h2><table><tr><th>算法</th><th>最好</th><th>平均</th><th>最坏</th></tr><tr><td>快排</td><td>O(nlogn)</td><td>O(nlogn)</td><td>O(n^2)</td></tr></table><h2>树</h2><p>二叉搜索树 → AVL 树 → 红黑树，理解平衡因子的概念。</p>',
   '常见数据结构和排序算法的速查表，适合面试前快速回顾',
   'STUDENT', 'cs', '["算法","数据结构","面试"]', '/covers/dsa-cheatsheet.png', 7, 1, 1, 310, 11, 1980, 1, '2026-06-10 21:00:00'),

(14, '操作系统期末重点整理',
   '<h2>进程管理</h2><p>进程状态转换图（就绪/运行/阻塞）、PCB、上下文切换</p><h2>内存管理</h2><p>分页（Page）、分段（Segment）、虚拟内存、页面置换算法（FIFO/LRU/OPT）</p>',
   '操作系统核心概念速记，涵盖进程管理、内存管理和文件系统',
   'STUDENT', 'cs', '["操作系统","期末","速记"]', '/covers/os-review.png', 8, 1, 1, 205, 8, 1230, 1, '2026-06-02 20:00:00'),

(15, '英语语法思维导图',
   '<h2>时态体系</h2><p>以时间轴的方式展示 16 种时态的内在逻辑关系，一张图搞定所有时态。</p><h2>从句体系</h2><p>名词性从句（主/宾/表/同位语）、定语从句、状语从句的区别和引导词。</p>',
   '一张图搞定英语16种时态和三大从句，语法学习从此不再难',
   'STUDENT', 'eng', '["英语","语法","思维导图"]', '/covers/grammar-mindmap.png', 11, 4, 1, 178, 6, 1050, 1, '2026-05-28 15:00:00'),

(16, '计算机网络 TCP/IP 协议栈详解',
   '<h2>应用层</h2><p>HTTP/HTTPS、DNS、FTP、SMTP</p><h2>传输层</h2><p>TCP 三次握手四次挥手、流量控制、拥塞控制；UDP 无连接特性</p><h2>网络层</h2><p>IP 协议、路由算法（RIP/OSPF/BGP）</p>',
   '从应用层到链路层的完整协议栈讲解，面试高频考点全覆盖',
   'STUDENT', 'cs', '["计算机网络","TCP/IP","面试"]', '/covers/network-tcpip.png', 9, 1, 1, 235, 10, 1560, 1, '2026-06-04 19:00:00'),

(17, '考研数学一真题错题本',
   '<h2>高数易错点</h2><p>极限计算中的等价无穷小替换条件、定积分与反常积分的区别、级数收敛域判断</p><h2>线代易错点</h2><p>矩阵可逆的充要条件（7个）、特征向量正交化（施密特）</p>',
   '整理近三年考研数学一真题中的高频易错题，附带详细解析',
   'STUDENT', 'math', '["考研","数学一","错题"]', '/covers/math-errors.png', 12, 2, 1, 290, 13, 1870, 1, '2026-05-30 10:00:00'),

(18, '校园生活：期末复习效率提升法',
   '<h2>番茄工作法改良版</h2><p>45 分钟专注 + 10 分钟休息的循环，每 4 个循环一个长休息。配合 Forest App 使用效果更佳。</p><h2>费曼学习法</h2><p>把学到的知识讲给零基础的人听，讲不清楚的地方就是没掌握的地方。</p>',
   '分享几个高效复习方法，帮助你在期末周事半功倍',
   'STUDENT', 'other', '["学习方法","效率","期末"]', '/covers/study-tips.png', 13, 6, 1, 95, 3, 620, 1, '2026-06-01 08:00:00');


-- ------------------------------------------------------------
-- 9. 评论数据 (24 条) — 树形结构示例
-- ------------------------------------------------------------
INSERT INTO comment (id, note_id, user_id, parent_id, reply_to_user_id, content, like_count, status, create_time) VALUES

-- ===== 笔记1(Java八股文) 评论区 =====
(1,  1, 6,  NULL, NULL, '老师讲得太清楚了！JVM 内存模型这部分我终于理顺了！期待下一期并发编程部分',  15, 1, '2026-06-08 10:30:00'),
(2,  1, 2,  1,    6,    '加油！并发编程篇已经在写了，预计下周发布',                                           6,  1, '2026-06-08 11:00:00'),
(3,  1, 8,  1,    6,    '同感！之前一直搞不懂 GC 的四种算法区别，这篇一张表就讲明白了',                              4,  1, '2026-06-08 11:30:00'),
(4,  1, 10, 1,    6,    '+1 收藏了，期末复习正好用上',                                                                       3,  1, '2026-06-08 12:00:00'),
(5,  1, 7,  NULL, NULL, '请教老师，Spring Boot 自动配置原理和条件注解的关系能在下一篇详细讲吗？',                   9,  1, '2026-06-08 14:00:00'),
(6,  1, 2,  5,    7,    '好的，已经记下来了！下一篇安排 Spring Boot 专题',                                           7,  1, '2026-06-08 15:00:00'),
(7,  1, 9,  NULL, NULL, '收藏了！谢谢老师的用心整理',                                                                   5,  1, '2026-06-09 08:00:00'),

-- ===== 笔记7(便签App) 评论区 =====
(8,  7, 7,  NULL, NULL, '这个便签界面设计得好好看！配色也很舒服，求源码',                                             8,  1, '2026-06-09 10:00:00'),
(9,  7, 6,  8,    7,    'GitHub 上搜 memo-app-vue 就能找到，MIT 协议开源的',                                            4,  1, '2026-06-09 11:00:00'),
(10, 7, 13, 8,    7,    '找到了！已经 fork 下来开始魔改了',                                                               2,  1, '2026-06-09 12:00:00'),

-- ===== 笔记4(Vue3指南) 评论区 =====
(11, 4, 10, NULL, NULL, 'Vue 3 的 Proxy 响应式真的比 Vue 2 优雅太多了！之前用 $set 的痛点终于没了',                        6,  1, '2026-05-15 20:00:00'),
(12, 4, 3,  11,   10,   '是的，而且 Composition API 让逻辑复用变得非常方便，推荐试试 useMouse 这种组合式函数',           5,  1, '2026-05-16 09:00:00'),

-- ===== 笔记13(数据结构) 评论区 =====
(13, 13, 11, NULL, NULL, '这个速查表太实用了！正好明天面试，过一遍心里有底',                                                10, 1, '2026-06-11 08:00:00'),
(14, 13, 7,  13,   11,   '加油加油！面经也分享一下呗',                                                                    3,  1, '2026-06-11 08:30:00'),

-- ===== 笔记9(C指针) 评论区 =====
(15, 9, 12, NULL, NULL, '指针图解太直观了！之前一直云里雾里的函数指针终于看懂了',                                             7,  1, '2026-06-06 16:00:00'),
(16, 9, 8,  NULL, NULL, '建议再出一期 C 语言内存管理的，malloc/free 和内存泄漏排查',                                            5,  1, '2026-06-06 17:00:00'),

-- ===== 笔记2(高数复习) 评论区 =====
(17, 2, 6,  NULL, NULL, '定积分分部积分法那部分总结得太好了，我以前老搞混 uv 的选择顺序',                                          4,  1, '2026-06-04 20:00:00'),
(18, 2, 2,  17,   6,    '有个记忆口诀：反对幂三指，按这个顺序选 u 就行',                                              3,  1, '2026-06-04 20:30:00'),

-- ===== 笔记12(Python爬虫) 评论区 =====
(19, 12, 14, NULL, NULL, 'Scrapy 那部分能再详细一点吗？想了解一下 Middleware 的用法',                                                3,  1, '2026-06-09 15:00:00'),
(20, 12, 10, 19,   14,   '同求！反爬策略那块也很感兴趣，特别是验证码识别',                                                      2,  1, '2026-06-09 16:00:00'),

-- ===== 笔记17(考研错题) 评论区 =====
(21, 17, 6,  NULL, NULL, '那个等价无穷小替换的充要条件我之前总踩坑，这篇总结得太及时了！',                                             6,  1, '2026-05-31 22:00:00'),
(22, 17, 12, NULL, NULL, '施密特正交化我也老算错，建议增加几个例题',                                                                  4,  1, '2026-05-31 23:00:00'),

-- ===== 笔记5(线代复习) 评论区 =====
(23, 5, 10, NULL, NULL, '特征值那块讲得很清晰，矩阵相似对角化的条件终于弄明白了',                                                      3,  1, '2026-06-02 19:00:00'),

-- ===== 笔记18(效率方法) 评论区 =====
(24, 18, 14, NULL, NULL, '番茄工作法 + Forest App 的组合我试了一周，效率确实提高了不少！推荐给大家',                                   5,  1, '2026-06-02 10:00:00');


-- ------------------------------------------------------------
-- 10. 操作日志数据 (10 条)
-- ------------------------------------------------------------
INSERT INTO operation_log (id, user_id, username, operation, method, params, ip, duration, status, create_time) VALUES
(1,  2, '张明远',   '用户登录',          'AuthController.login',       '{"username":"T2022001"}',                    '192.168.1.100', 120, 1, '2026-06-10 08:00:00'),
(2,  2, '张明远',   '发布干货',          'NoteController.create',      '{"title":"Java 面试八股文核心总结"}',           '192.168.1.100', 45,  1, '2026-06-07 10:00:01'),
(3,  2, '张明远',   '编辑干货',          'NoteController.update',      '{"id":1,"title":"Java 面试八股文核心总结"}',     '192.168.1.100', 32,  1, '2026-06-08 09:00:00'),
(4,  6, '林雨桐',   '用户登录',          'AuthController.login',       '{"username":"S2022001"}',                    '192.168.1.101', 95,  1, '2026-06-09 08:30:00'),
(5,  6, '林雨桐',   '发布笔记',          'NoteController.create',      '{"title":"前端实战：高颜值随身便签 App"}',         '192.168.1.101', 55,  1, '2026-06-08 20:00:01'),
(6,  6, '林雨桐',   '发表评论',          'CommentController.create',   '{"noteId":1,"content":"老师讲得太清楚了..."}',   '192.168.1.101', 28,  1, '2026-06-08 10:30:01'),
(7,  1, '系统管理员','删除违规笔记',     'NoteController.delete',      '{"id":99}',                                  '192.168.1.1',   18,  0, '2026-06-09 22:00:00'),
(8,  3, '王丽华',   '用户登录',          'AuthController.login',       '{"username":"T2023001"}',                    '192.168.1.102', 110, 1, '2026-06-10 07:00:00'),
(9,  7, '陈浩然',   '用户登录',          'AuthController.login',       '{"username":"S2022002"}',                    '192.168.2.50',  88,  1, '2026-06-11 07:45:00'),
(10, 10,'刘子轩',   '加入班级',          'ClassController.join',       '{"classId":5,"inviteCode":"DS2023-CLASS1"}', '192.168.2.51',  62,  1, '2026-06-10 14:00:00');


-- ================================================================
-- ====================== 初始化完成验证 =======================
-- ================================================================

-- 设置自增起始值（避免后续插入与测试数据冲突）
ALTER TABLE sys_role           AUTO_INCREMENT = 100;
ALTER TABLE sys_permission     AUTO_INCREMENT = 100;
ALTER TABLE sys_user           AUTO_INCREMENT = 100;
ALTER TABLE sys_user_role      AUTO_INCREMENT = 100;
ALTER TABLE sys_role_permission AUTO_INCREMENT = 100;
ALTER TABLE class_info         AUTO_INCREMENT = 100;
ALTER TABLE user_class         AUTO_INCREMENT = 100;
ALTER TABLE note               AUTO_INCREMENT = 100;
ALTER TABLE comment            AUTO_INCREMENT = 100;
ALTER TABLE operation_log      AUTO_INCREMENT = 100;

-- 输出初始化报告
SELECT 'OK 春藤笔记数据库初始化完成！' AS message;
SELECT TABLE_NAME        AS '表名',
       TABLE_ROWS        AS '数据行数',
       TABLE_COMMENT     AS '表注释'
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'chunteng'
ORDER BY TABLE_NAME;

