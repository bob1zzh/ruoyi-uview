-- ============================================
-- 菜单清理脚本
-- 保留：
-- 系统管理：菜单管理、字典管理
-- 系统监控：定时任务
-- 删除：
-- 1. 原生若依中不需要的菜单
-- 2. 自定义的订单管理
-- 3. 自定义的商品库存管理
-- 4. 系统工具、若依官网
-- 说明：
-- 1. 脚本会同时清理 sys_menu 和 sys_role_menu
-- 2. 系统管理、系统监控会调整到左侧菜单最下面
-- ============================================

SET NAMES utf8mb4;

DROP TEMPORARY TABLE IF EXISTS temp_delete_menu_ids;
CREATE TEMPORARY TABLE temp_delete_menu_ids (
    menu_id BIGINT PRIMARY KEY
);

-- ============================================
-- 1. 收集原生若依中需要删除的菜单
-- ============================================

-- 系统管理：只保留 菜单管理(102)、字典管理(105) 及其按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_id IN (100, 101, 103, 104, 106, 107, 108);

-- 原生菜单按钮：删除不保留菜单下的按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_id BETWEEN 1000 AND 1011
   OR menu_id BETWEEN 1016 AND 1024
   OR menu_id BETWEEN 1030 AND 1045;

-- 系统监控：只保留 定时任务(110) 及其按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_id IN (109, 111, 112, 113, 114, 500, 501);

-- 原生监控按钮：删除不保留菜单下的按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_id BETWEEN 1046 AND 1048;

-- 系统工具、若依官网
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_id IN (3, 4, 115, 116, 117)
   OR menu_id BETWEEN 1055 AND 1060;

-- ============================================
-- 2. 收集自定义“订单管理”整棵菜单树
-- ============================================

-- 顶级目录：订单管理
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE parent_id = 0
  AND menu_type = 'M'
  AND (menu_name = '订单管理' OR path = 'orderManage' OR route_name = 'OrderManage');

-- 子菜单：订单管理
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT c.menu_id
FROM sys_menu c
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '订单管理' OR p.path = 'orderManage' OR p.route_name = 'OrderManage');

-- 按钮：订单管理下全部按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT f.menu_id
FROM sys_menu f
INNER JOIN sys_menu c ON f.parent_id = c.menu_id
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '订单管理' OR p.path = 'orderManage' OR p.route_name = 'OrderManage');

-- 兜底：按权限补充删除订单管理按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE perms LIKE 'app:order:%';

-- ============================================
-- 3. 收集自定义“商品库存管理”整棵菜单树
-- ============================================

-- 顶级目录：商品库存管理
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE parent_id = 0
  AND menu_type = 'M'
  AND (menu_name = '商品库存管理' OR path = 'productManage' OR route_name = 'ProductManage');

-- 子菜单：商品库存管理下全部菜单
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT c.menu_id
FROM sys_menu c
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '商品库存管理' OR p.path = 'productManage' OR p.route_name = 'ProductManage');

-- 按钮：商品库存管理下全部按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT f.menu_id
FROM sys_menu f
INNER JOIN sys_menu c ON f.parent_id = c.menu_id
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '商品库存管理' OR p.path = 'productManage' OR p.route_name = 'ProductManage');

-- 兜底：按权限补充删除商品、分类、规格相关按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE perms LIKE 'app:category:%'
   OR perms LIKE 'app:product:%'
   OR perms LIKE 'app:productSku:%';

-- ============================================
-- 4. 收集自定义“用户管理”整棵菜单树
-- ============================================

-- 顶级目录：用户管理
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE parent_id = 0
  AND menu_type = 'M'
  AND (menu_name = '用户管理' OR path = 'other' OR route_name = 'Other');

-- 子菜单：用户管理下全部菜单
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT c.menu_id
FROM sys_menu c
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '用户管理' OR p.path = 'other' OR p.route_name = 'Other');

-- 按钮：用户管理下全部按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT f.menu_id
FROM sys_menu f
INNER JOIN sys_menu c ON f.parent_id = c.menu_id
INNER JOIN sys_menu p ON c.parent_id = p.menu_id
WHERE p.parent_id = 0
  AND p.menu_type = 'M'
  AND (p.menu_name = '用户管理' OR p.path = 'other' OR p.route_name = 'Other');

-- 兜底：按权限补充删除用户相关按钮
INSERT IGNORE INTO temp_delete_menu_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE perms LIKE 'app:user:%'
   OR perms LIKE 'app:userBalanceLog:%'
   OR perms LIKE 'app:rechargeLog:%';

-- ============================================
-- 5. 执行删除
-- ============================================

DELETE rm
FROM sys_role_menu rm
INNER JOIN temp_delete_menu_ids t ON rm.menu_id = t.menu_id;

DELETE m
FROM sys_menu m
INNER JOIN temp_delete_menu_ids t ON m.menu_id = t.menu_id;

DROP TEMPORARY TABLE IF EXISTS temp_delete_menu_ids;

-- ============================================
-- 6. 调整保留菜单排序
-- 让系统管理、系统监控排在最下面
-- ============================================

UPDATE sys_menu
SET order_num = 98
WHERE menu_id = 1;

UPDATE sys_menu
SET order_num = 99
WHERE menu_id = 2;

UPDATE sys_menu
SET order_num = 1
WHERE menu_id = 102;

UPDATE sys_menu
SET order_num = 2
WHERE menu_id = 105;

UPDATE sys_menu
SET order_num = 1
WHERE menu_id = 110;

-- ============================================
-- 清理完成
-- 保留结构：
-- 系统管理
--   ├── 菜单管理
--   └── 字典管理
-- 系统监控
--   └── 定时任务
-- 且这两个顶级菜单会排在左侧最下面
-- ============================================
