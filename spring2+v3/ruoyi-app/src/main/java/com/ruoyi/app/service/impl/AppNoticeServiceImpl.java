package com.ruoyi.app.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.AppNoticeMapper;
import com.ruoyi.app.domain.AppNotice;
import com.ruoyi.app.service.IAppNoticeService;

/**
 * 通知表 服务层实现
 *
 * @author ruoyi
 */
@Service
public class AppNoticeServiceImpl implements IAppNoticeService
{
    @Autowired
    private AppNoticeMapper appNoticeMapper;

    /**
     * 查询通知信息
     *
     * @param id 通知ID
     * @return 通知信息
     */
    @Override
    public AppNotice selectAppNoticeById(Long id)
    {
        return appNoticeMapper.selectAppNoticeById(id);
    }

    /**
     * 查询通知列表
     *
     * @param appNotice 通知信息
     * @return 通知集合
     */
    @Override
    public List<AppNotice> selectAppNoticeList(AppNotice appNotice)
    {
        return appNoticeMapper.selectAppNoticeList(appNotice);
    }

    /**
     * 新增通知
     *
     * @param appNotice 通知信息
     * @return 结果
     */
    @Override
    public int insertAppNotice(AppNotice appNotice)
    {
        return appNoticeMapper.insertAppNotice(appNotice);
    }

    /**
     * 修改通知
     *
     * @param appNotice 通知信息
     * @return 结果
     */
    @Override
    public int updateAppNotice(AppNotice appNotice)
    {
        return appNoticeMapper.updateAppNotice(appNotice);
    }

    /**
     * 删除通知
     *
     * @param id 通知ID
     * @return 结果
     */
    @Override
    public int deleteAppNoticeById(Long id)
    {
        return appNoticeMapper.deleteAppNoticeById(id);
    }

    /**
     * 批量删除通知
     *
     * @param ids 需要删除的通知ID
     * @return 结果
     */
    @Override
    public int deleteAppNoticeByIds(Long[] ids)
    {
        return appNoticeMapper.deleteAppNoticeByIds(ids);
    }
}