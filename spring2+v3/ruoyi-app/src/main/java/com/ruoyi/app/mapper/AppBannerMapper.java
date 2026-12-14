package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.AppBanner;

/**
 * 轮播图表 Mapper接口
 *
 * @author ruoyi
 */
public interface AppBannerMapper
{
    /**
     * 查询轮播图信息
     *
     * @param id 轮播图ID
     * @return 轮播图信息
     */
    public AppBanner selectAppBannerById(Long id);

    /**
     * 查询轮播图列表
     *
     * @param appBanner 轮播图信息
     * @return 轮播图集合
     */
    public List<AppBanner> selectAppBannerList(AppBanner appBanner);

    /**
     * 新增轮播图
     *
     * @param appBanner 轮播图信息
     * @return 结果
     */
    public int insertAppBanner(AppBanner appBanner);

    /**
     * 修改轮播图
     *
     * @param appBanner 轮播图信息
     * @return 结果
     */
    public int updateAppBanner(AppBanner appBanner);

    /**
     * 删除轮播图
     *
     * @param id 轮播图ID
     * @return 结果
     */
    public int deleteAppBannerById(Long id);

    /**
     * 批量删除轮播图
     *
     * @param ids 需要删除的轮播图ID
     * @return 结果
     */
    public int deleteAppBannerByIds(Long[] ids);
}