package com.ruoyi.app.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.AppPetMapper;
import com.ruoyi.app.domain.AppPet;
import com.ruoyi.app.service.IAppPetService;

/**
 * 宠物列表 服务层实现
 *
 * @author ruoyi
 */
@Service
public class AppPetServiceImpl implements IAppPetService
{
    @Autowired
    private AppPetMapper appPetMapper;

    /**
     * 查询宠物信息
     *
     * @param id 宠物ID
     * @return 宠物信息
     */
    @Override
    public AppPet selectAppPetById(Long id)
    {
        return appPetMapper.selectAppPetById(id);
    }

    /**
     * 查询宠物列表
     *
     * @param appPet 宠物信息
     * @return 宠物集合
     */
    @Override
    public List<AppPet> selectAppPetList(AppPet appPet)
    {
        return appPetMapper.selectAppPetList(appPet);
    }

    /**
     * 新增宠物
     *
     * @param appPet 宠物信息
     * @return 结果
     */
    @Override
    public int insertAppPet(AppPet appPet)
    {
        return appPetMapper.insertAppPet(appPet);
    }

    /**
     * 修改宠物
     *
     * @param appPet 宠物信息
     * @return 结果
     */
    @Override
    public int updateAppPet(AppPet appPet)
    {
        return appPetMapper.updateAppPet(appPet);
    }

    /**
     * 删除宠物
     *
     * @param id 宠物ID
     * @return 结果
     */
    @Override
    public int deleteAppPetById(Long id)
    {
        return appPetMapper.deleteAppPetById(id);
    }

    /**
     * 批量删除宠物
     *
     * @param ids 需要删除的宠物ID
     * @return 结果
     */
    @Override
    public int deleteAppPetByIds(Long[] ids)
    {
        return appPetMapper.deleteAppPetByIds(ids);
    }
}