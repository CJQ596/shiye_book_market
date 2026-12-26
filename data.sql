-- ============================================================
-- 校园二手书交易平台 · 初始化演示数据
-- 先执行 schema.sql，再执行本脚本：
--   mysql -uroot -p --default-character-set=utf8mb4 < data.sql
-- 演示账号 admin / student / zhixing / xiaoyu，初始密码均为 123456（仅课程演示）。
-- 数据库中仅保存 BCrypt 哈希，不保存明文密码。
-- 数据规模：10 用户（含 1 管理员、1 禁用演示用户）、5 分类、15 本在售 + 2 本已下架 + 1 本已逻辑删除、5 条留言。
-- 说明：学号 student（id=2）名下 9 本未删除二手书，用于演示“我的发布”第二页。
-- ============================================================

USE `book_market`;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM `message`;
DELETE FROM `book`;
DELETE FROM `category`;
DELETE FROM `user`;
ALTER TABLE `message` AUTO_INCREMENT = 1;
ALTER TABLE `book` AUTO_INCREMENT = 1;
ALTER TABLE `category` AUTO_INCREMENT = 1;
ALTER TABLE `user` AUTO_INCREMENT = 1;
SET FOREIGN_KEY_CHECKS = 1;

-- 初始密码均为 123456；每个哈希均以 $2a$ 开头，是可校验的 BCrypt 结果。
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `phone`, `role`, `status`, `create_time`) VALUES
(1, 'admin',   '$2a$10$QR/I87UGnz8hwEQEWIjt6u.wrp1mwgINg.eqdzi.r0L/k4Zo4hZKi', '藏书阁管理员', NULL, 'ADMIN', 1, '2026-09-01 08:00:00'),
(2, 'student', '$2a$10$FUfHJFwp75fc.INDrRqLA.C2g/KSu9be4xDeQAbaLjxE28h4GB4p6', '林小满', '13800138002', 'USER', 1, '2026-09-03 09:10:00'),
(3, 'zhixing', '$2a$10$QR/I87UGnz8hwEQEWIjt6u.wrp1mwgINg.eqdzi.r0L/k4Zo4hZKi', '陈知行', '13800138003', 'USER', 1, '2026-09-05 10:20:00'),
(4, 'xiaoyu',  '$2a$10$FUfHJFwp75fc.INDrRqLA.C2g/KSu9be4xDeQAbaLjxE28h4GB4p6', '苏小雨', '13800138004', 'USER', 1, '2026-09-08 11:30:00'),
(5, 'oldbook',  '$2a$10$QR/I87UGnz8hwEQEWIjt6u.wrp1mwgINg.eqdzi.r0L/k4Zo4hZKi', '唐大川', NULL, 'USER', 0, '2026-10-12 13:40:00'),
(6, 'reading', '$2a$10$FUfHJFwp75fc.INDrRqLA.C2g/KSu9be4xDeQAbaLjxE28h4GB4p6', '周予安', '13800138006', 'USER', 1, '2026-10-20 09:00:00'),
(7, 'bookworm', '$2a$10$QR/I87UGnz8hwEQEWIjt6u.wrp1mwgINg.eqdzi.r0L/k4Zo4hZKi', '许知夏', '13800138007', 'USER', 1, '2026-11-02 10:15:00'),
(8, 'page_turner', '$2a$10$FUfHJFwp75fc.INDrRqLA.C2g/KSu9be4xDeQAbaLjxE28h4GB4p6', '沈一诺', NULL, 'USER', 1, '2026-11-12 15:30:00'),
(9, 'inkdrop', '$2a$10$QR/I87UGnz8hwEQEWIjt6u.wrp1mwgINg.eqdzi.r0L/k4Zo4hZKi', '顾南风', '13800138009', 'USER', 1, '2026-12-01 08:45:00'),
(10, 'quietreader', '$2a$10$FUfHJFwp75fc.INDrRqLA.C2g/KSu9be4xDeQAbaLjxE28h4GB4p6', '江晚晴', '13800138010', 'USER', 1, '2026-12-05 19:20:00');

INSERT INTO `category` (`id`, `name`, `enabled`) VALUES
(1, '教材', 1),
(2, '教辅', 1),
(3, '文学', 1),
(4, '计算机', 1),
(5, '其他', 1);

INSERT INTO `book` (`id`, `title`, `category_id`, `seller_id`, `price`, `condition_level`, `description`, `cover_path`, `status`, `create_time`) VALUES
(1, '活着', 3, 2, 18.00, '九成新', '余华代表作，平装正版，书脊完好，内页干净无划线。课后读完，希望它继续被翻阅。', 'seed_01.jpg', 'ON_SALE', '2026-12-26 10:30:00'),
(2, 'Java核心技术 卷I（原书第12版）', 4, 2, 56.00, '八成新', 'Java 入门经典，覆盖基础语法、集合、并发等核心内容。前几章有少量铅笔笔记，不影响阅读。', 'seed_02.jpg', 'ON_SALE', '2026-12-25 19:20:00'),
(3, '高等数学（第七版）上册', 1, 2, 24.50, '八成新', '同济大学数学系编，高等数学上册。重点章节有课堂笔记和例题批注，适合期末复习。', 'seed_03.jpg', 'ON_SALE', '2026-12-25 14:10:00'),
(4, '百年孤独', 3, 2, 22.00, '九成新', '南海出版公司范晔译本，精装带护封。只读过一遍，书角无折痕。', 'seed_04.jpg', 'ON_SALE', '2026-12-24 21:05:00'),
(5, '算法导论（原书第3版）', 4, 2, 68.00, '七成新', '经典算法教材，书页边缘有正常翻阅痕迹，部分图论章节有荧光笔标注。', 'seed_05.jpg', 'ON_SALE', '2026-12-24 16:40:00'),
(6, '大学英语四级真题+解析', 2, 2, 12.00, '有笔记', '近三年四级真题汇编，听力部分有手写笔记，阅读和写作部分大多空白。', 'seed_06.jpg', 'ON_SALE', '2026-12-23 20:15:00'),
(7, '平凡的世界（全三册）', 3, 2, 49.00, '九成新', '茅盾文学奖作品，全三册平装，整体保存较好，无缺页，适合整套收藏阅读。', 'seed_07.jpg', 'ON_SALE', '2026-12-22 18:00:00'),
(8, 'MySQL必知必会', 4, 2, 29.90, '全新', '多买了一本，全新未拆封，课程设计与数据库入门都适用。', 'seed_08.jpg', 'ON_SALE', '2026-12-21 11:30:00'),
(9, '线性代数（第六版）', 1, 2, 16.00, '八成新', '同济版线性代数教材，前两章有少量铅笔演算，可擦除。', 'seed_09.jpg', 'ON_SALE', '2026-12-20 09:45:00'),
(10, '考研英语一真题超精读', 2, 3, 25.00, '七成新', '从句长分析到作文范文都有，历年真题完整，适合备考打基础。', 'seed_10.jpg', 'ON_SALE', '2026-12-19 22:10:00'),
(11, '深入理解计算机系统（原书第3版）', 4, 3, 72.00, '九成新', 'CSAPP 经典教材，只重点读了前六章，内页干净，书脊平整。', 'seed_11.jpg', 'ON_SALE', '2026-12-18 15:30:00'),
(12, '围城', 3, 3, 15.00, '八成新', '钱钟书先生代表作，旧版平装，纸张自然泛黄，品相良好。', 'seed_12.jpg', 'ON_SALE', '2026-12-17 13:20:00'),
(13, '大学物理实验教程', 1, 3, 11.50, '有笔记', '实验原理与数据处理部分有手写记录，可作复习参考。', 'seed_13.jpg', 'ON_SALE', '2026-12-16 10:00:00'),
(14, '代码整洁之道', 4, 3, 35.00, '九成新', '软件工程与编程习惯经典读物，阅读体验很好。', 'seed_14.jpg', 'ON_SALE', '2026-12-15 19:50:00'),
(15, '月亮与六便士', 3, 4, 19.80, '全新', '全新未拆封，买重了。毛姆经典，欢迎校内自提。', 'seed_15.jpg', 'ON_SALE', '2026-12-14 16:25:00'),
(16, '计算机网络（第8版）', 1, 4, 32.00, '九成新', '谢希仁编著，已暂时下架，准备留作复习。', 'seed_16.jpg', 'OFF_SHELF', '2026-12-13 14:00:00'),
(17, '摄影构图从入门到精通', 5, 4, 20.00, '八成新', '摄影入门书籍，含实拍示例，因已借给同学暂时下架。', 'seed_17.jpg', 'OFF_SHELF', '2026-12-12 09:20:00'),
(18, '公务员考试行测真题（旧版）', 5, 2, 9.90, '有笔记', '旧版真题，因已售出删除，用于演示逻辑删除后不在任何普通列表展示。', 'seed_18.jpg', 'DELETED', '2026-12-11 08:30:00');

INSERT INTO `message` (`id`, `book_id`, `user_id`, `content`, `create_time`) VALUES
(1, 1, 3, '同学你好，书里有没有缺页？', '2026-12-26 11:00:00'),
(2, 1, 2, '没有缺页，内页很干净，欢迎图书馆门口自提～', '2026-12-26 11:08:00'),
(3, 2, 4, 'Java 这本还有吗？周三下午方便取吗？', '2026-12-25 20:02:00'),
(4, 11, 2, 'CSAPP 还在吗？想看看目录和书角照片。', '2026-12-18 16:10:00'),
(5, 15, 3, '全新未拆封的话我要了，怎么联系？', '2026-12-14 18:30:00');
