package com.ruoyi.app.constant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.common.config.OssConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysConfigService;

/**
 * App 用户相关常量（默认头像等）
 */
@Component
public class AppUserConstants
{
    /** 小程序预设头像 sys_config.config_key */
    public static final String MINI_AVATAR_KEY = "app.mini.avatar";

    /** yml 兜底默认头像 */
    @Value("${app.defaultAvatar:/default/default-avatar.png}")
    private String defaultAvatar;

    @Autowired
    private OssConfig ossConfig;

    @Autowired(required = false)
    private ISysConfigService sysConfigService;

    public boolean shouldUseDefaultAvatar(String avatar)
    {
        if (avatar == null || avatar.trim().isEmpty())
        {
            return true;
        }
        String normalized = avatar.trim();
        String currentDefault = getDefaultAvatar();
        return normalized.equals(currentDefault)
            || normalized.equals(defaultAvatar)
            || normalized.contains("dicebear.com");
    }

    /**
     * 优先读后台「协议配置-预设小程序头像」，否则用 application.yml
     */
    public String getDefaultAvatar()
    {
        if (sysConfigService != null)
        {
            String dbAvatar = sysConfigService.selectConfigByKey(MINI_AVATAR_KEY);
            if (StringUtils.isNotEmpty(dbAvatar))
            {
                return resolveAvatar(dbAvatar.trim());
            }
        }
        return resolveAvatar(defaultAvatar);
    }

    private String resolveAvatar(String avatar)
    {
        if (StringUtils.isEmpty(avatar))
        {
            return "/default/default-avatar.png";
        }
        String value = avatar.trim();
        if (value.startsWith("http://") || value.startsWith("https://") || value.startsWith("/"))
        {
            return value;
        }
        String prefix = StringUtils.isEmpty(ossConfig.getUrlPrefix()) ? "" : ossConfig.getUrlPrefix().replaceAll("/+$", "");
        return prefix + "/" + value.replaceAll("^/+", "");
    }
}
