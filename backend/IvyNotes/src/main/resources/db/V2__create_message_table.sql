-- 消息表
CREATE TABLE IF NOT EXISTS message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    type VARCHAR(50) DEFAULT 'SYSTEM' COMMENT '消息类型: COMMENT/REPLY/SYSTEM',
    content TEXT COMMENT '消息内容',
    note_id BIGINT COMMENT '关联笔记ID',
    note_title VARCHAR(200) COMMENT '关联笔记标题',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_receiver_read (receiver_id, is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';