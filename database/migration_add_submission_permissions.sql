-- ============================================
-- Migration: Add submission permissions for RBAC
-- ============================================

-- 1. Add submission permissions
INSERT IGNORE INTO `permission` (`id`, `name`, `description`) VALUES
(21, 'submission:create',   '提交代码'),
(22, 'submission:list-all', '查看全部提交记录');

-- 2. super-admin (role_id=1): all permissions
INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`) VALUES
(1, 21),
(1, 22);

-- 3. student (role_id=2): submit only
INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`) VALUES
(2, 21);

-- 4. teacher (role_id=3): view all submissions only
INSERT IGNORE INTO `role_permission` (`role_id`, `permission_id`) VALUES
(3, 22);
