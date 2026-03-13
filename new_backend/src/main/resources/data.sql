-- 确保使用正确的数据库
USE study_system;

-- ==========================================
-- 1. 准备基础数据 (学习资料 & 问题)
-- 创建者 ID 均为 1
-- ==========================================

-- 插入学习资料 (study_materials)
-- create_by = 1
INSERT INTO study_materials (title, video_url, content, create_by, status) VALUES
                                                                              ('Java 基础入门教程', 'https://example.com/videos/java_basic.mp4', '本章介绍 Java 的历史、环境搭建及 Hello World。', 1, 1),
                                                                              ('MySQL 高级查询技巧', 'https://example.com/videos/mysql_adv.mp4', '深入讲解 Join, Subquery, Index 优化等知识点。', 1, 1),
                                                                              ('Spring Boot 实战项目', 'https://example.com/videos/spring_boot.mp4', '从零开始构建一个电商后台管理系统。', 1, 1),
                                                                              ('前端 Vue3 组件化开发', 'https://example.com/videos/vue3_comp.mp4', '学习 Composition API 及组件通信机制。', 1, 1),
                                                                              ('数据结构与算法精讲', NULL, '文本版教程：链表、栈、队列、排序算法详解。', 1, 1);

-- 插入学习提问 (study_question)
-- user_id (创建者) = 1
INSERT INTO study_question (user_id, title, content, status) VALUES
                                                                 (1, '如何理解 Java 中的多态？', '在面试中经常问到多态，能否用通俗的例子解释一下向上转型和向下转型？', 1),
                                                                 (1, 'MySQL 索引失效的场景有哪些？', '我在写 SQL 时发现有时候走了索引，有时候没走，具体有哪些坑需要注意？', 1),
                                                                 (1, 'Spring Bean 的生命周期是怎样的？', '请详细描述从实例化到销毁的完整过程，以及各个扩展点的作用。', 1);

-- 插入学习过程记录 (study_process_log)
-- user_id (记录者/创建者) = 1 (假设是老师写的示范笔记，或者用户1的学习记录)
INSERT INTO study_process_log (user_id, title, content, duration_minutes, feedback_score) VALUES
                                                                                              (1, 'Java 第一章学习笔记', '记录了 JDK 安装过程中的常见问题及解决方案。', 45, 5),
                                                                                              (1, 'MySQL 索引优化心得', '通过 Explain 分析慢查询，成功将查询时间从 2s 降低到 0.01s。', 90, 5),
                                                                                              (1, 'Vue3 响应式原理探索', '阅读源码后对 Proxy 有了更深的理解。', 60, 4);


-- ==========================================
-- 2. 生成互动数据 (收藏 & 计划)
-- 目标用户 ID 均为 2 (即用户 2 在执行这些操作)
-- ==========================================

-- 用户 2 收藏学习资料 (study_materials_collect)
-- 假设用户 2 收藏了 ID 为 1, 2, 4 的资料
INSERT INTO study_materials_collect (study_materials_id, user_id) VALUES
                                                                      (1, 2),
                                                                      (2, 2),
                                                                      (4, 2);

-- 用户 2 收藏学习问题 (study_question_collect)
-- 假设用户 2 收藏了 ID 为 1, 3 的问题
INSERT INTO study_question_collect (study_question_id, user_id) VALUES
                                                                    (1, 2),
                                                                    (3, 2);

-- 用户 2 制定学习计划 (study_plan)
-- 假设用户 2 将资料 1 和 资料 3 加入了学习计划
INSERT INTO study_plan (user_id, study_materials_id, plan_name, status, progress) VALUES
                                                                                      (2, 1, 'Java 入门冲刺计划', 0, 35),
                                                                                      (2, 3, 'Spring Boot 周末特训', 0, 10);


-- ==========================================
-- 3. 生成评论/回答数据 (study_question_comment)
-- 场景：用户 2 对用户 1 提出的问题进行回答
-- ==========================================

-- 用户 2 回答问题 ID 1 (关于多态)
INSERT INTO study_question_comment (study_question_id, user_id, comment) VALUES
    (1, 2, '多态简单来说就是“父类引用指向子类对象”。比如 Animal a = new Dog(); 这样 a 调用方法时执行的是 Dog 的逻辑。');

-- 用户 2 回答问题 ID 2 (关于索引)
INSERT INTO study_question_comment (study_question_id, user_id, comment) VALUES
    (2, 2, '常见的失效场景有：模糊查询以%开头、类型隐式转换、对索引列进行运算等。');

-- 用户 2 回答问题 ID 3 (关于 Bean 生命周期)
INSERT INTO study_question_comment (study_question_id, user_id, comment) VALUES
    (3, 2, '主要步骤包括：实例化 -> 属性赋值 -> 初始化前(BeanPostProcessor) -> 初始化(@PostConstruct) -> 初始化后 -> 使用 -> 销毁。');

-- ==========================================
-- 验证查询 (可选)
-- ==========================================
-- SELECT * FROM study_materials WHERE create_by = 1;
-- SELECT * FROM study_materials_collect WHERE user_id = 2;
-- SELECT * FROM study_question WHERE user_id = 1;
-- SELECT * FROM study_question_comment WHERE user_id = 2;