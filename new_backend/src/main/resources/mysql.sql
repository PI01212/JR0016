use study_system;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


alter table user
    add role varchar(50) null comment '角色';

INSERT INTO user (username, account, password_hash, email, address, avatar, role)
VALUES ('admin', 'admin', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, NULL, 'admin');

CREATE TABLE `study_materials` (
                                   `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                   `title` VARCHAR(255) DEFAULT NULL COMMENT '标题',
                                   `video_url` VARCHAR(512) DEFAULT NULL COMMENT '视频地址',
                                   `content` TEXT DEFAULT NULL COMMENT '内容',
                                   `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
                                   `status` INT(11) DEFAULT NULL COMMENT '状态',
                                   `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                   `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习资料表';

CREATE TABLE `study_materials_collect` (
                                           `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                           `study_materials_id` BIGINT(20) NOT NULL COMMENT '学习资料ID',
                                           `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
                                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
                                           PRIMARY KEY (`id`),
    -- 联合唯一索引：防止用户重复收藏同一资料
                                           UNIQUE KEY `uk_user_material` (`user_id`, `study_materials_id`),
    -- 普通索引：加速根据资料ID查询谁收藏了它（可选）
                                           KEY `idx_study_materials_id` (`study_materials_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习资料收藏表';

CREATE TABLE `study_question` (
                                  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `user_id` BIGINT(20) NOT NULL COMMENT '创建者用户ID',
                                  `title` VARCHAR(255) NOT NULL COMMENT '问题标题',
                                  `content` TEXT NOT NULL COMMENT '问题详细内容',
                                  `status` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已上架，2-已下架',
                                  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  KEY `idx_user_id` (`user_id`) COMMENT '索引：方便查询用户发布的问题',
                                  KEY `idx_status` (`status`) COMMENT '索引：方便按状态筛选',
                                  KEY `idx_title` (`title`) COMMENT '索引：方便标题模糊查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习提问表';

CREATE TABLE `study_question_comment` (
                                          `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                          `study_question_id` BIGINT(20) NOT NULL COMMENT '关联的问题ID',
                                          `user_id` BIGINT(20) NOT NULL COMMENT '回答者/评论者ID',
                                          `comment` TEXT NOT NULL COMMENT '评论内容',
                                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                          PRIMARY KEY (`id`),
                                          KEY `idx_question_id` (`study_question_id`) COMMENT '索引：快速查询某问题的所有评论',
                                          KEY `idx_user_id` (`user_id`) COMMENT '索引：快速查询某用户的评论'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习问题评论/回答表';

CREATE TABLE `study_question_collect` (
                                          `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                          `study_question_id` BIGINT(20) NOT NULL COMMENT '关联的问题ID',
                                          `user_id` BIGINT(20) NOT NULL COMMENT '收藏者用户ID',
                                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
                                          PRIMARY KEY (`id`),
    -- 【关键】联合唯一索引：防止同一用户重复收藏同一问题
                                          UNIQUE KEY `uk_user_question` (`user_id`, `study_question_id`),
    -- 索引：加速查询某问题的所有收藏者（可选）
                                          KEY `idx_question_id` (`study_question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习问题收藏表';

CREATE TABLE `study_plan` (
                              `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                              `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
                              `study_materials_id` BIGINT(20) NOT NULL COMMENT '学习资料ID',
                              `plan_name` VARCHAR(255) DEFAULT NULL COMMENT '自定义计划名称（可选，如"每日英语"）',
                              `status` TINYINT(4) NOT NULL DEFAULT 0 COMMENT '计划状态：0-学习中，1-已完成，2-已放弃',
                              `progress` INT(11) DEFAULT 0 COMMENT '学习进度百分比 0-100',
                              `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入计划时间',
                              `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
                              PRIMARY KEY (`id`),
    -- 【关键】联合唯一索引：防止用户将同一资料重复加入同一个计划（或重复加入）
                              UNIQUE KEY `uk_user_material` (`user_id`, `study_materials_id`),
    -- 索引：加速查询用户的计划列表
                              KEY `idx_user_id` (`user_id`),
    -- 索引：加速查询某资料被多少人加入了计划
                              KEY `idx_material_id` (`study_materials_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户学习计划表';


CREATE TABLE `study_process_log` (
                                     `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                     `user_id` BIGINT(20) NOT NULL COMMENT '学生用户ID',
                                     `title` VARCHAR(255) NOT NULL COMMENT '记录标题，如"第三章学习笔记"',
                                     `content` TEXT NOT NULL COMMENT '详细反馈内容/笔记/心得',
                                     `duration_minutes` INT(11) DEFAULT 0 COMMENT '本次学习耗时（分钟）',
                                     `feedback_score` TINYINT(4) DEFAULT 5 COMMENT '自我评分/满意度 1-5星',
                                     `status` TINYINT(4) DEFAULT 1 COMMENT '状态：1-正常，0-已删除（逻辑删除可选，这里用物理删除）',
                                     `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (`id`),
    -- 索引：加速查询某学生的所有记录
                                     KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生学习过程反馈与记录表';