SET NAMES utf8mb4;

-- 小程序预设头像（登录 Logo / 用户默认头像），后台协议配置页维护
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
SELECT '小程序预设头像', 'app.mini.avatar', '', 'N', 'admin', NOW(), '小程序登录页 Logo 与用户默认头像'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_config WHERE config_key = 'app.mini.avatar'
);
