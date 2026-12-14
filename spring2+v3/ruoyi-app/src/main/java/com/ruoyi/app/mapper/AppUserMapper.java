package com.ruoyi.app.mapper;

import java.util.List;
import com.ruoyi.app.domain.AppUser;

public interface AppUserMapper
{
    public AppUser selectAppUserById(Long id);
    public AppUser selectAppUserByPhone(String phone);
    public AppUser selectAppUserByInviteCode(String inviteCode);
    public List<AppUser> selectAppUserList(AppUser appUser);
    public int insertAppUser(AppUser appUser);
    public int updateAppUser(AppUser appUser);
    public int deleteAppUserById(Long id);
    public int deleteAppUserByIds(Long[] ids);
}
