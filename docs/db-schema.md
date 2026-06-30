# 春藤笔记 — 数据库设计文档

## 一、ER 图（文字版）

```
sys_role ──┐                    note
  │         │                    │
  │    sys_user_role             ├── user_id → sys_user
  │         │                    ├── class_id → class_info
sys_permission ──┐               └──  (comment 外键)
  │              │
  │   sys_role_permission
  │
sys_user ──┬── user_class ── class_info
            │
            ├── note (user_id)
            ├── comment (user_id)
            └── operation_log (user_id)
```

## 二、表结构详解

### 2.1 sys_user（用户表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK AUTO_INCREMENT | 用户ID |
| username | VARCHAR(32) | UNIQUE NOT NULL | 用户名/学号/工号 |
| password | VARCHAR(128) | NOT NULL | BCrypt加密 |
| real_name | VARCHAR(32) | NOT NULL | 真实姓名 |
| phone | VARCHAR(16) | - | 手机号 |
| email | VARCHAR(64) | - | 邮箱 |
| avatar | VARCHAR(255) | - | 头像URL |
| gender | TINYINT | DEFAULT 0 | 0未知 1男 2女 |
| status | TINYINT | DEFAULT 1 | 0禁用 1正常 |
| create_time | DATETIME | DEFAULT NOW() | 注册时间 |
| update_time | DATETIME | ON UPDATE NOW() | 更新时间 |

索引: `idx_username`, `idx_phone`, `idx_status`

### 2.2 sys_role（角色表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | 角色ID |
| role_code | VARCHAR(32) | UNIQUE NOT NULL | ADMIN/TEACHER/STUDENT |
| role_name | VARCHAR(32) | NOT NULL | 管理员/教师/学生 |
| description | VARCHAR(128) | - | 角色描述 |

### 2.3 sys_user_role（用户-角色关联表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK→sys_user.id | |
| role_id | BIGINT | FK→sys_role.id | |

唯一约束: `uk_user_role (user_id, role_id)`

### 2.4 sys_permission（权限表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| perm_code | VARCHAR(64) | UNIQUE NOT NULL | `note:delete`, `user:manage` |
| perm_name | VARCHAR(64) | NOT NULL | 权限名称 |

### 2.5 sys_role_permission（角色-权限关联）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| role_id | BIGINT | FK→sys_role.id | |
| permission_id | BIGINT | FK→sys_permission.id | |

唯一约束: `uk_role_perm (role_id, permission_id)`

### 2.6 note（笔记/干货表）★核心业务表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| title | VARCHAR(128) | NOT NULL | 标题 |
| content | TEXT | NOT NULL | HTML/Markdown内容 |
| summary | VARCHAR(255) | - | 摘要(列表展示用) |
| type | VARCHAR(16) | DEFAULT 'STUDENT' | STUDENT/TEACHER |
| subject | VARCHAR(32) | - | cs/math/eng/other |
| tags | VARCHAR(255) | - | JSON数组字符串 |
| user_id | BIGINT | FK→sys_user.id | 作者ID |
| class_id | BIGINT | FK→class_info.id | 班级ID |
| is_public | TINYINT | DEFAULT 1 | 是否公开 |
| star_count | INT | DEFAULT 0 | 收藏数 |
| comment_count | INT | DEFAULT 0 | 评论数 |
| view_count | INT | DEFAULT 0 | 浏览量 |
| status | TINYINT | DEFAULT 1 | 0删除 1正常 2草稿 |

索引: `idx_user_id`, `idx_type`, `idx_subject`, `idx_class_id`, `idx_create_time`, `FULLTEXT( title, content)`

### 2.7 comment（评论表）★树形结构

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| note_id | BIGINT | FK→note.id | |
| user_id | BIGINT | FK→sys_user.id | 评论者 |
| parent_id | BIGINT | FK→comment.id (自引用) | 父评论(树形) |
| reply_to_user_id | BIGINT | FK→sys_user.id | 被回复人 |
| content | TEXT | NOT NULL | |
| like_count | INT | DEFAULT 0 | |
| status | TINYINT | DEFAULT 1 | 0删除 1正常 |

树形结构说明: `parent_id = NULL` 为一级评论; `parent_id` 指向其他记录为二级回复。

### 2.8 class_info（班级表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| name | VARCHAR(64) | NOT NULL | 班级名称 |
| grade | VARCHAR(16) | - | 年级 |
| major | VARCHAR(64) | - | 专业 |
| teacher_id | BIGINT | FK→sys_user.id | 班导师 |
| invite_code | VARCHAR(32) | UNIQUE | 邀请码 |
| student_count | INT | DEFAULT 0 | 学生人数 |

### 2.9 user_class（用户-班级关联）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK→sys_user.id | |
| class_id | BIGINT | FK→class_info.id | |

唯一约束: `uk_user_class (user_id, class_id)`

### 2.10 operation_log（操作日志表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK | |
| user_id | BIGINT | FK→sys_user.id | |
| username | VARCHAR(32) | - | 冗余用户名 |
| operation | VARCHAR(64) | NOT NULL | LOGIN/LOGOUT/INSERT/UPDATE/DELETE |
| method | VARCHAR(255) | - | 请求方法全路径 |
| params | TEXT | - | 请求参数(JSON) |
| ip | VARCHAR(45) | - | IPv4/IPv6 |
| duration | BIGINT | - | 执行耗时(ms) |
| status | TINYINT | DEFAULT 1 | 0失败 1成功 |

---

## 三、RBAC 权限模型

```
                  sys_permission
                       ↑
                       │ N:M
                  sys_role_permission
                       │
                  sys_role
                       ↑
                       │ N:M
                  sys_user_role
                       │
                  sys_user
```

角色-权限分配:
- **ADMIN**: 全部权限 (12项)
- **TEACHER**: user:list, note:create/edit/delete/view, comment:create/delete, class:manage, stats:view, file:upload (10项)
- **STUDENT**: note:create/edit/view, comment:create, file:upload (5项)

---

## 四、初始测试数据统计

| 表 | 记录数 |
|------|--------|
| sys_user | 11 (1管理员+3教师+7学生) |
| sys_role | 3 |
| sys_user_role | 11 |
| sys_permission | 12 |
| sys_role_permission | 27 |
| class_info | 5 |
| user_class | 7 |
| note | 12 (6教师干货+6学生笔记) |
| comment | 10 (树形结构) |
| operation_log | 7 |

> 总计 **95 条**初始数据，远超 30 条要求。
