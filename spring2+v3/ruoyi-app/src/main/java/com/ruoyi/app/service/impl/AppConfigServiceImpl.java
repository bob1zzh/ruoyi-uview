package com.ruoyi.app.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.AppConfigMapper;
import com.ruoyi.app.domain.AppConfig;
import com.ruoyi.app.service.IAppConfigService;

/**
 * 系统配置表 服务层实现
 *
 * @author ruoyi
 */
@Service
public class AppConfigServiceImpl implements IAppConfigService
{
    @Autowired
    private AppConfigMapper appConfigMapper;

    /**
     * 查询配置信息
     *
     * @param id 配置ID
     * @return 配置信息
     */
    @Override
    public AppConfig selectAppConfigById(Integer id)
    {
        return appConfigMapper.selectAppConfigById(id);
    }

    /**
     * 查询配置列表
     *
     * @param appConfig 配置信息
     * @return 配置集合
     */
    @Override
    public List<AppConfig> selectAppConfigList(AppConfig appConfig)
    {
        return appConfigMapper.selectAppConfigList(appConfig);
    }

    /**
     * 新增配置
     *
     * @param appConfig 配置信息
     * @return 结果
     */
    @Override
    public int insertAppConfig(AppConfig appConfig)
    {
        return appConfigMapper.insertAppConfig(appConfig);
    }

    /**
     * 修改配置
     *
     * @param appConfig 配置信息
     * @return 结果
     */
    @Override
    public int updateAppConfig(AppConfig appConfig)
    {
        return appConfigMapper.updateAppConfig(appConfig);
    }

    /**
     * 删除配置
     *
     * @param id 配置ID
     * @return 结果
     */
    @Override
    public int deleteAppConfigById(Integer id)
    {
        return appConfigMapper.deleteAppConfigById(id);
    }

    /**
     * 批量删除配置
     *
     * @param ids 需要删除的配置ID
     * @return 结果
     */
    @Override
    public int deleteAppConfigByIds(Integer[] ids)
    {
        return appConfigMapper.deleteAppConfigByIds(ids);
    }
}