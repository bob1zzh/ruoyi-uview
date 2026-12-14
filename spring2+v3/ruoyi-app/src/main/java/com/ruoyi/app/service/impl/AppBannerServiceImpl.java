package com.ruoyi.app.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.AppBannerMapper;
import com.ruoyi.app.domain.AppBanner;
import com.ruoyi.app.service.IAppBannerService;

/**
 * 轮播图表 服务层实现
 *
 * @author ruoyi
 */
@Service
public class AppBannerServiceImpl implements IAppBannerService
{
    @Autowired
    private AppBannerMapper appBannerMapper;

    /**
     * 查询轮播图信息
     *
     * @param id 轮播图ID
     * @return 轮播图信息
     */
    @Override
    public AppBanner selectAppBannerById(Long id)
    {
        return appBannerMapper.selectAppBannerById(id);
    }

    /**
     * 查询轮播图列表
     *
     * @param appBanner 轮播图信息
     * @return 轮播图集合
     */
    @Override
    public List<AppBanner> selectAppBannerList(AppBanner appBanner)
    {
        return appBannerMapper.selectAppBannerList(appBanner);
    }

    /**
     * 新增轮播图
     *
     * @param appBanner 轮播图信息
     * @return 结果
     */
    @Override
    public int insertAppBanner(AppBanner appBanner)
    {
        return appBannerMapper.insertAppBanner(appBanner);
    }

    /**
     * 修改轮播图
     *
     * @param appBanner 轮播图信息
     * @return 结果
     */
    @Override
    public int updateAppBanner(AppBanner appBanner)
    {
        return appBannerMapper.updateAppBanner(appBanner);
    }

    /**
     * 删除轮播图
     *
     * @param id 轮播图ID
     * @return 结果
     */
    @Override
    public int deleteAppBannerById(Long id)
    {
        return appBannerMapper.deleteAppBannerById(id);
    }

    /**
     * 批量删除轮播图
     *
     * @param ids 需要删除的轮播图ID
     * @return 结果
     */
    @Override
    public int deleteAppBannerByIds(Long[] ids)
    {
        return appBannerMapper.deleteAppBannerByIds(ids);
    }
}