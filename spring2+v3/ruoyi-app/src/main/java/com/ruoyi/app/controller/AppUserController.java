package com.ruoyi.app.controller;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.domain.AppUser;
import com.ruoyi.app.service.IAppUserService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户表 前端控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/user")
@MyToken(required = false)
public class AppUserController extends BaseController
{
    @Autowired
    private IAppUserService appUserService;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 查询用户列表
     */
    @PostMapping("/userList")
    public Map<String, Object> userList(@RequestBody(required = false) Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "操作成功");

        AppUser query = new AppUser();
        if (params != null) {
            if (params.get("phone") != null) {
                query.setPhone(String.valueOf(params.get("phone")));
            }
            if (params.get("nickname") != null) {
                query.setNickname(String.valueOf(params.get("nickname")));
            }
        }
        List<AppUser> list = appUserService.selectAppUserList(query);

        response.put("data", list);
        return response;
    }

    /**
     * 查询用户列表（分页，后台管理用）
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AppUser appUser)
    {
        startPage();
        List<AppUser> list = appUserService.selectAppUserList(appUser);
        return getDataTable(list);
    }

    /**
     * 获取用户详细信息
     */
    @PostMapping("/userInfo")
    public Map<String, Object> getInfo(@RequestBody Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();

        Long id = parseLong(params.get("id"));
        if (id == null) {
            response.put("code", 400);
            response.put("msg", "id不能为空");
            return response;
        }

        AppUser user = appUserService.selectAppUserById(id);
        if (user == null) {
            response.put("code", 404);
            response.put("msg", "用户不存在");
            return response;
        }

        response.put("code", 200);
        response.put("msg", "操作成功");
        response.put("data", toUserDetail(user));
        return response;
    }

    /**
     * 获取用户详细信息（后台管理用）
     */
    @PostMapping("/info")
    public AjaxResult getInfo(@RequestBody AppUser appUser)
    {
        return AjaxResult.success(appUserService.selectAppUserById(appUser.getId()));
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppUser appUser)
    {
        return toAjax(appUserService.insertAppUser(appUser));
    }

    /**
     * 修改用户
     */
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody AppUser appUser)
    {
        return toAjax(appUserService.updateAppUser(appUser));
    }

    /**
     * 删除用户
     */
    @PostMapping("/remove")
    public AjaxResult remove(@RequestBody Long[] ids)
    {
        return toAjax(appUserService.deleteAppUserByIds(ids));
    }

    private Map<String, Object> toUserDetail(AppUser user) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", user.getId());
        detail.put("phone", user.getPhone());
        detail.put("nickname", user.getNickname());
        detail.put("avatar", user.getAvatar());
        detail.put("parentId", user.getParentId());
        detail.put("bindTime", user.getBindTime() != null ? dateFormat.format(user.getBindTime()) : "");
        detail.put("pidQrcode", user.getPidQrcode());
        detail.put("inviteCode", user.getInviteCode());
        detail.put("createdAt", user.getCreatedAt() != null ? dateFormat.format(user.getCreatedAt()) : "");
        return detail;
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
