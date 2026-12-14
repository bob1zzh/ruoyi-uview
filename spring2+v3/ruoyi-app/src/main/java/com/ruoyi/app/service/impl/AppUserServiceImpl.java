package com.ruoyi.app.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.AppUserMapper;
import com.ruoyi.app.domain.AppUser;
import com.ruoyi.app.service.IAppUserService;

@Service
public class AppUserServiceImpl implements IAppUserService
{
    @Autowired
    private AppUserMapper appUserMapper;

    @Override
    public AppUser selectAppUserById(Long id)
    {
        return appUserMapper.selectAppUserById(id);
    }

    @Override
    public AppUser selectAppUserByPhone(String phone)
    {
        return appUserMapper.selectAppUserByPhone(phone);
    }

    @Override
    public AppUser selectAppUserByInviteCode(String inviteCode)
    {
        return appUserMapper.selectAppUserByInviteCode(inviteCode);
    }

    @Override
    public List<AppUser> selectAppUserList(AppUser appUser)
    {
        return appUserMapper.selectAppUserList(appUser);
    }

    @Override
    public int insertAppUser(AppUser appUser)
    {
        if (appUser.getCreatedAt() == null)
        {
            appUser.setCreatedAt(new Date());
        }
        return appUserMapper.insertAppUser(appUser);
    }

    @Override
    public int updateAppUser(AppUser appUser)
    {
        return appUserMapper.updateAppUser(appUser);
    }

    @Override
    public int deleteAppUserById(Long id)
    {
        return appUserMapper.deleteAppUserById(id);
    }

    @Override
    public int deleteAppUserByIds(Long[] ids)
    {
        return appUserMapper.deleteAppUserByIds(ids);
    }
}
