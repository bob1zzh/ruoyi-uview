SET NAMES utf8mb4;

UPDATE sys_config
SET config_name = '小程序预设头像',
    remark = '小程序登录页 Logo 与用户默认头像'
WHERE config_key = 'app.mini.avatar';
