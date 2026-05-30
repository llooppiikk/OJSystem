-- ============================================
-- OJ System - Test Data Seed Script
-- Adds problems, test cases, contests, tags
-- Safe to re-run (uses INSERT IGNORE)
-- ============================================

SET NAMES utf8mb4;

-- ============================================
-- 1. New Problems (IDs 12, 13, 14)
-- ============================================

-- P0005: 素数判断
INSERT IGNORE INTO `problem` (`id`, `problem_id`, `title`, `time_limit`, `memory_limit`, `stack_limit`,
  `description`, `input_description`, `output_description`, `source`, `difficulty`,
  `create_user`, `update_user`)
VALUES (12, 'P0005', '素数判断', 1000, 256, 128,
  '给定一个正整数 N，判断它是否为素数。\n素数是指除了 1 和它本身以外，不能被其他整数整除的大于 1 的正整数。',
  '一行一个正整数 N（1 ≤ N ≤ 10^6）',
  '如果是素数输出 YES，否则输出 NO',
  'zzcoder', 1, 1, 1);

-- P0006: 斐波那契数列
INSERT IGNORE INTO `problem` (`id`, `problem_id`, `title`, `time_limit`, `memory_limit`, `stack_limit`,
  `description`, `input_description`, `output_description`, `source`, `difficulty`,
  `create_user`, `update_user`)
VALUES (13, 'P0006', '斐波那契数列', 1000, 256, 128,
  '斐波那契数列的定义如下：\nF(0) = 0\nF(1) = 1\nF(n) = F(n-1) + F(n-2)，其中 n ≥ 2\n\n给定一个非负整数 N，请计算 F(N) 的值。',
  '一行一个非负整数 N（0 ≤ N ≤ 45）',
  '输出 F(N) 的值',
  'zzcoder', 1, 1, 1);

-- P0007: 回文判断
INSERT IGNORE INTO `problem` (`id`, `problem_id`, `title`, `time_limit`, `memory_limit`, `stack_limit`,
  `description`, `input_description`, `output_description`, `source`, `difficulty`,
  `create_user`, `update_user`)
VALUES (14, 'P0007', '回文判断', 1000, 256, 128,
  '给定一个只包含大小写字母的字符串 S，判断它是否为回文字符串。\n回文字符串是指正着读和反着读都一样的字符串。\n提示：判断时忽略大小写。',
  '一行一个字符串 S（1 ≤ |S| ≤ 1000），只包含大小写字母',
  '如果是回文输出 YES，否则输出 NO',
  'zzcoder', 0, 1, 1);

-- ============================================
-- 2. Test Cases for New Problems
-- ============================================

-- P0005 (pid=12) 素数判断 test cases
INSERT IGNORE INTO `test_case` (`id`, `pid`, `input`, `output`, `is_sample`) VALUES
(14, 12, '2', 'YES', 1),
(15, 12, '4', 'NO', 1),
(16, 12, '17', 'YES', 0),
(17, 12, '1', 'NO', 0),
(18, 12, '999983', 'YES', 0),
(19, 12, '1000000', 'NO', 0);

-- P0006 (pid=13) 斐波那契数列 test cases
INSERT IGNORE INTO `test_case` (`id`, `pid`, `input`, `output`, `is_sample`) VALUES
(20, 13, '0', '0', 1),
(21, 13, '1', '1', 1),
(22, 13, '10', '55', 1),
(23, 13, '20', '6765', 0),
(24, 13, '45', '1134903170', 0);

-- P0007 (pid=14) 回文判断 test cases
INSERT IGNORE INTO `test_case` (`id`, `pid`, `input`, `output`, `is_sample`) VALUES
(25, 14, 'aba', 'YES', 1),
(26, 14, 'abc', 'NO', 1),
(27, 14, 'Aba', 'YES', 0),
(28, 14, 'racecar', 'YES', 0),
(29, 14, 'zzcoder', 'NO', 0);

-- ============================================
-- 3. Problem-Tag Associations
-- ============================================

-- P0005 素数判断 -> 数学(tag 15)
INSERT IGNORE INTO `problem_tag` (`pid`, `tid`) VALUES (12, 15);

-- P0006 斐波那契 -> 数学(tag 15), 动态规划(tag 2)
INSERT IGNORE INTO `problem_tag` (`pid`, `tid`) VALUES (13, 15), (13, 2);

-- P0007 回文判断 -> 字符串(tag 10), 双指针(tag 20)
INSERT IGNORE INTO `problem_tag` (`pid`, `tid`) VALUES (14, 10), (14, 20);

-- ============================================
-- 4. New Contests
-- ============================================

-- Contest 2: 算法入门练习赛 (active, started)
INSERT IGNORE INTO `contest` (`id`, `title`, `description`, `start_time`, `end_time`, `duration`,
  `status`, `visible`, `type`, `create_user`)
VALUES (2, '算法入门练习赛', '面向初学者的算法练习赛，包含基础题目。\n每题可多次提交，按通过题数和罚时排名。',
  '2026-05-22 09:00:00', '2026-05-22 12:00:00', 180, 1, 0, 0, 1);

-- Contest 3: 数据结构挑战赛 (upcoming)
INSERT IGNORE INTO `contest` (`id`, `title`, `description`, `start_time`, `end_time`, `duration`,
  `status`, `visible`, `type`, `create_user`)
VALUES (3, '数据结构挑战赛', '考察常见数据结构的运用，包括字符串处理、数学计算等。',
  '2026-05-25 14:00:00', '2026-05-25 16:00:00', 120, 0, 0, 0, 1);

-- ============================================
-- 5. Contest-Problem Associations
-- ============================================

-- Contest 2: A->P0001(两数之和), B->P0002(求最大值), C->P0005(素数判断), D->P0007(回文判断)
INSERT IGNORE INTO `contest_problem` (`id`, `display_id`, `contest_id`, `pid`) VALUES
(3, 'A', 2, 1),
(4, 'B', 2, 2),
(5, 'C', 2, 12),
(6, 'D', 2, 14);

-- Contest 3: A->P0003(阶乘计算), B->P0004(字符串反转), C->P0006(斐波那契)
INSERT IGNORE INTO `contest_problem` (`id`, `display_id`, `contest_id`, `pid`) VALUES
(7, 'A', 3, 9),
(8, 'B', 3, 10),
(9, 'C', 3, 13);

-- ============================================
-- 6. Additional hidden test cases for existing problems
--    (to ensure WA detection works properly)
-- ============================================

-- P0001 (pid=1) 两数之和 - add hidden cases
INSERT IGNORE INTO `test_case` (`id`, `pid`, `input`, `output`, `is_sample`) VALUES
(30, 1, '0 0', '0', 0),
(31, 1, '-10 10', '0', 0),
(32, 1, '1000000000 1000000000', '2000000000', 0);

-- P0002 (pid=2) 求最大值 - add hidden cases
INSERT IGNORE INTO `test_case` (`id`, `pid`, `input`, `output`, `is_sample`) VALUES
(33, 2, '0 0', '0', 0),
(34, 2, '100 1', '100', 0),
(35, 2, '-100 -1', '-1', 0);

-- ============================================
-- 7. Register the admin user for Contest 2
-- ============================================
INSERT IGNORE INTO `contest_user` (`contest_id`, `user_id`) VALUES (2, 1);
