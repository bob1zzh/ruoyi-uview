package com.ruoyi.app.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.constant.AppUserConstants;
import com.ruoyi.app.domain.AppConfig;
import com.ruoyi.app.service.DistributionRewardService;
import com.ruoyi.app.service.IAppConfigService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysConfigMapper;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 协议管理表 前端控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/config")
@MyToken(required = false)
public class AppConfigController extends BaseController
{
    private static final String INVITE_REWARD_NAME = "邀请注册奖励余额";
    private static final String DIRECT_ORDER_RATE_NAME = "直属下级下单奖励比例";
    private static final String INDIRECT_ORDER_RATE_NAME = "间接下级下单奖励比例";

    private static final String MINI_AVATAR_NAME = "小程序预设头像";

    @Autowired
    private IAppConfigService appConfigService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    /**
     * 查询配置列表
     */
    @PostMapping("/configList")
    public AjaxResult configList(@RequestBody AppConfig appConfig)
    {
        List<AppConfig> list = appConfigService.selectAppConfigList(appConfig);
        return success(list);
    }

    /**
     * 查询配置列表（分页，后台管理用）
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AppConfig appConfig)
    {
        startPage();
        List<AppConfig> list = appConfigService.selectAppConfigList(appConfig);
        return getDataTable(list);
    }

    /**
     * 获取配置详细信息
     */
    @PostMapping("/configInfo")
    public AjaxResult getInfo(@RequestBody AppConfig appConfig)
    {
        return success(appConfigService.selectAppConfigById(appConfig.getId()));
    }

    /**
     * 新增配置
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppConfig appConfig)
    {
        return toAjax(appConfigService.insertAppConfig(appConfig));
    }

    /**
     * 修改配置
     */
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody AppConfig appConfig)
    {
        return toAjax(appConfigService.updateAppConfig(appConfig));
    }

    /**
     * 删除配置
     */
    @PostMapping("/remove")
    public AjaxResult remove(@RequestBody Integer[] ids)
    {
        return toAjax(appConfigService.deleteAppConfigByIds(ids));
    }

    /**
     * 查询小程序预设头像（登录 Logo / 用户默认头像）
     */
    @PostMapping("/miniAvatarInfo")
    public AjaxResult miniAvatarInfo()
    {
        Map<String, Object> result = new HashMap<>();
        result.put("avatar", sysConfigService.selectConfigByKey(AppUserConstants.MINI_AVATAR_KEY));
        return success(result);
    }

    /**
     * 保存小程序预设头像
     */
    @PostMapping("/miniAvatarEdit")
    public AjaxResult miniAvatarEdit(@RequestBody Map<String, Object> params)
    {
        String avatar = params.get("avatar") == null ? "" : String.valueOf(params.get("avatar")).trim();
        if (avatar.isEmpty())
        {
            return error("请上传预设头像");
        }
        saveOrUpdateSysConfig(MINI_AVATAR_NAME, AppUserConstants.MINI_AVATAR_KEY, avatar, "小程序登录页 Logo 与用户默认头像");
        return success();
    }

    @PostMapping("/distributionRewardInfo")
    public AjaxResult distributionRewardInfo()
    {
        Map<String, Object> result = new HashMap<>();
        result.put("inviteReward", sysConfigService.selectConfigByKey(DistributionRewardService.INVITE_REWARD_KEY));
        result.put("directOrderRate", sysConfigService.selectConfigByKey(DistributionRewardService.DIRECT_ORDER_RATE_KEY));
        result.put("indirectOrderRate", sysConfigService.selectConfigByKey(DistributionRewardService.INDIRECT_ORDER_RATE_KEY));
        return success(result);
    }

    @PostMapping("/distributionRewardEdit")
    public AjaxResult distributionRewardEdit(@RequestBody Map<String, Object> params)
    {
        String inviteReward = trimValue(params.get("inviteReward"));
        String directOrderRate = trimValue(params.get("directOrderRate"));
        String indirectOrderRate = trimValue(params.get("indirectOrderRate"));

        if (!isNonNegativeNumber(inviteReward) || !isNonNegativeNumber(directOrderRate) || !isNonNegativeNumber(indirectOrderRate))
        {
            return error("分销奖励只能填写大于等于0的数字");
        }

        saveOrUpdateSysConfig(INVITE_REWARD_NAME, DistributionRewardService.INVITE_REWARD_KEY, inviteReward, "邀请成功绑定一个下级后，给上级奖励多少余额");
        saveOrUpdateSysConfig(DIRECT_ORDER_RATE_NAME, DistributionRewardService.DIRECT_ORDER_RATE_KEY, directOrderRate, "直属下级确认收货后，按订单金额百分比奖励上级余额");
        saveOrUpdateSysConfig(INDIRECT_ORDER_RATE_NAME, DistributionRewardService.INDIRECT_ORDER_RATE_KEY, indirectOrderRate, "间接下级确认收货后，按订单金额百分比奖励上上级余额");
        return success();
    }

    private void saveOrUpdateSysConfig(String configName, String configKey, String configValue, String remark)
    {
        SysConfig query = new SysConfig();
        query.setConfigKey(configKey);
        SysConfig existConfig = sysConfigMapper.selectConfig(query);
        if (existConfig == null)
        {
            SysConfig config = new SysConfig();
            config.setConfigName(configName);
            config.setConfigKey(configKey);
            config.setConfigValue(configValue);
            config.setConfigType("N");
            config.setRemark(remark);
            sysConfigService.insertConfig(config);
            return;
        }

        existConfig.setConfigName(configName);
        existConfig.setConfigValue(configValue);
        existConfig.setRemark(remark);
        sysConfigService.updateConfig(existConfig);
    }

    private String trimValue(Object value)
    {
        return value == null ? "0" : String.valueOf(value).trim();
    }

    private boolean isNonNegativeNumber(String value)
    {
        return value.matches("^\\d+(\\.\\d{1,2})?$");
    }

}
