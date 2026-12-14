package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.AppPet;

/**
 * 宠物列表 Mapper接口
 *
 * @author ruoyi
 */
public interface AppPetMapper
{
    /**
     * 查询宠物信息
     *
     * @param id 宠物ID
     * @return 宠物信息
     */
    public AppPet selectAppPetById(Long id);

    /**
     * 查询宠物列表
     *
     * @param appPet 宠物信息
     * @return 宠物集合
     */
    public List<AppPet> selectAppPetList(AppPet appPet);

    /**
     * 新增宠物
     *
     * @param appPet 宠物信息
     * @return 结果
     */
    public int insertAppPet(AppPet appPet);

    /**
     * 修改宠物
     *
     * @param appPet 宠物信息
     * @return 结果
     */
    public int updateAppPet(AppPet appPet);

    /**
     * 删除宠物
     *
     * @param id 宠物ID
     * @return 结果
     */
    public int deleteAppPetById(Long id);

    /**
     * 批量删除宠物
     *
     * @param ids 需要删除的宠物ID
     * @return 结果
     */
    public int deleteAppPetByIds(Long[] ids);
}