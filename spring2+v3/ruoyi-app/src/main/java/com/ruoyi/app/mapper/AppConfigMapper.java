package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.AppConfig;

/**
 * 系统配置表 Mapper接口
 *
 * @author ruoyi
 */
public interface AppConfigMapper
{
    /**
     * 查询配置信息
     *
     * @param id 配置ID
     * @return 配置信息
     */
    public AppConfig selectAppConfigById(Integer id);

    /**
     * 查询配置列表
     *
     * @param appConfig 配置信息
     * @return 配置集合
     */
    public List<AppConfig> selectAppConfigList(AppConfig appConfig);

    /**
     * 新增配置
     *
     * @param appConfig 配置信息
     * @return 结果
     */
    public int insertAppConfig(AppConfig appConfig);

    /**
     * 修改配置
     *
     * @param appConfig 配置信息
     * @return 结果
     */
    public int updateAppConfig(AppConfig appConfig);

    /**
     * 删除配置
     *
     * @param id 配置ID
     * @return 结果
     */
    public int deleteAppConfigById(Integer id);

    /**
     * 批量删除配置
     *
     * @param ids 需要删除的配置ID
     * @return 结果
     */
    public int deleteAppConfigByIds(Integer[] ids);
}