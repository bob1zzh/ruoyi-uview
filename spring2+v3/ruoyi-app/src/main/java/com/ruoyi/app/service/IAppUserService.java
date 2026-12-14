package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.AppUser;

public interface IAppUserService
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
