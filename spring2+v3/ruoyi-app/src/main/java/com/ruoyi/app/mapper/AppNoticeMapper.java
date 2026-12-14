package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.AppNotice;

/**
 * 通知表 Mapper接口
 *
 * @author ruoyi
 */
public interface AppNoticeMapper
{
    /**
     * 查询通知信息
     *
     * @param id 通知ID
     * @return 通知信息
     */
    public AppNotice selectAppNoticeById(Long id);

    /**
     * 查询通知列表
     *
     * @param appNotice 通知信息
     * @return 通知集合
     */
    public List<AppNotice> selectAppNoticeList(AppNotice appNotice);

    /**
     * 新增通知
     *
     * @param appNotice 通知信息
     * @return 结果
     */
    public int insertAppNotice(AppNotice appNotice);

    /**
     * 修改通知
     *
     * @param appNotice 通知信息
     * @return 结果
     */
    public int updateAppNotice(AppNotice appNotice);

    /**
     * 删除通知
     *
     * @param id 通知ID
     * @return 结果
     */
    public int deleteAppNoticeById(Long id);

    /**
     * 批量删除通知
     *
     * @param ids 需要删除的通知ID
     * @return 结果
     */
    public int deleteAppNoticeByIds(Long[] ids);
}