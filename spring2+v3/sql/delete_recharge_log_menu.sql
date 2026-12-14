-- ================================================
-- 删除充值记录菜单路由
-- 作用：
-- 1. 删除「充值记录」页面菜单及其按钮
-- 2. 同步清理角色菜单关联
-- 执行方式：/sql 代执行，或在数据库客户端手动执行
-- ================================================

SET NAMES utf8mb4;

DROP TEMPORARY TABLE IF EXISTS tmp_recharge_parent_ids;
DROP TEMPORARY TABLE IF EXISTS tmp_recharge_menu_ids;

CREATE TEMPORARY TABLE tmp_recharge_parent_ids (
    menu_id BIGINT PRIMARY KEY
);

CREATE TEMPORARY TABLE tmp_recharge_menu_ids (
    menu_id BIGINT PRIMARY KEY
);

INSERT IGNORE INTO tmp_recharge_parent_ids (menu_id)
SELECT menu_id
FROM sys_menu
WHERE menu_name = '充值记录'
   OR path = 'rechargeLog'
   OR route_name = 'AppRechargeLog'
   OR component = 'app/rechargeLog/index'
   OR perms LIKE 'app:rechargeLog:%';

INSERT IGNORE INTO tmp_recharge_menu_ids (menu_id)
SELECT menu_id
FROM tmp_recharge_parent_ids;

INSERT IGNORE INTO tmp_recharge_menu_ids (menu_id)
SELECT c.menu_id
FROM sys_menu c
INNER JOIN tmp_recharge_parent_ids p ON c.parent_id = p.menu_id;

DELETE rm
FROM sys_role_menu rm
INNER JOIN tmp_recharge_menu_ids t ON rm.menu_id = t.menu_id;

DELETE m
FROM sys_menu m
INNER JOIN tmp_recharge_menu_ids t ON m.menu_id = t.menu_id;

DROP TEMPORARY TABLE IF EXISTS tmp_recharge_parent_ids;
DROP TEMPORARY TABLE IF EXISTS tmp_recharge_menu_ids;

SELECT menu_id, menu_name, path, component, perms, route_name
FROM sys_menu
WHERE menu_name LIKE '%充值记录%'
   OR path = 'rechargeLog'
   OR route_name = 'AppRechargeLog'
   OR component = 'app/rechargeLog/index'
   OR perms LIKE 'app:rechargeLog:%';
