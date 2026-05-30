-- ============================================
-- OJ System - Admin Seed Data
-- Run this against your MySQL database to set up admin roles and permissions
-- ============================================

-- 1. Create admin and super-admin roles (skip if exist)
INSERT IGNORE INTO `role` (`id`, `name`, `description`) VALUES
(1, 'admin', '管理员'),
(2, 'super-admin', '超级管理员');

-- 2. Create all permissions (skip if exist)
INSERT IGNORE INTO `permission` (`id`, `name`, `description`) VALUES
(1,  'role:add',                   '添加角色'),
(2,  'role:update',                '修改角色'),
(3,  'role:delete',                '删除角色'),
(4,  'role:list',                  '查看角色列表'),
(5,  'role:add-permission',        '为角色分配权限'),
(6,  'user:add-role',              '为用户分配角色'),
(7,  'permission:list',            '查看权限列表'),
(8,  'problem:add',                '添加题目'),
(9,  'problem:update',             '修改题目'),
(10, 'problem:delete',             '删除题目'),
(11, 'problem:add-tag',            '为题目添加标签'),
(12, 'problem:delete-tag',         '删除题目标签'),
(13, 'problem:add-test-case',      '添加测试用例'),
(14, 'problem:delete-test-case',   '删除测试用例'),
(15, 'problem-tag:add',            '创建标签'),
(16, 'contest:create',             '创建比赛'),
(17, 'contest:list',               '查看比赛列表'),
(18, 'contest:update',             '修改比赛'),
(19, 'contest:delete',             '删除比赛'),
(20, 'contest:add-problem-to-contest', '添加题目到比赛');

-- 3. Assign all permissions to admin role (role_id=1)
INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `permission`;

-- 4. Assign all permissions to super-admin role (role_id=2)
INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `permission`;

-- ============================================
-- IMPORTANT: Replace YOUR_USER_ID with your actual user ID
-- Run this to find your user ID:
--   SELECT id, username FROM `user`;
-- Then run:
--   INSERT IGNORE INTO `user_role` (`user_id`, `role_id`) VALUES (YOUR_USER_ID, 1);
-- ============================================
