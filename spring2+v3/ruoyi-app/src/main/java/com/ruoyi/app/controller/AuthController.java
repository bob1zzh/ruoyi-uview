package com.ruoyi.app.controller;

import com.ruoyi.app.constant.AppUserConstants;
import com.ruoyi.app.domain.AppUser;
import com.ruoyi.app.security.AppTokenService;
import com.ruoyi.app.service.DistributionRewardService;
import com.ruoyi.app.service.IAppUserService;
import com.ruoyi.app.util.AppUserQrCodeUtils;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

/**
 * 认证控制器
 * 处理登录、注册等认证相关接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController extends BaseController {

    @Autowired
    private IAppUserService appUserService;

    @Autowired
    private AppTokenService appTokenService;

    @Autowired
    private AppUserConstants appUserConstants;

    @Autowired
    private DistributionRewardService distributionRewardService;

    @Value("${app.h5Domain:}")
    private String h5Domain;

    /**
     * 用户登录
     * POST /api/auth/login
     * @param loginBody 包含 phone, scene/in_code
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody Map<String, Object> loginBody) {
        String phone = (String) loginBody.get("phone");
        String inCode = (String) loginBody.get("in_code");
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        
        String inviteCode = inCode;
        
        AppUser user = null;
        
        if (phone != null && !phone.isEmpty()) {
            user = appUserService.selectAppUserByPhone(phone);
        }
        
        boolean isNewUser = false;
        if (user == null) {
            // 如果用户不存在，自动注册
            user = new AppUser();
            user.setPhone(phone);
            appUserService.insertAppUser(user);
            isNewUser = true;
        }
        
        // 绑定分销关系（仅对新用户或未绑定上级的用户）
        if (inviteCode != null && !inviteCode.isEmpty() && (isNewUser || user.getParentId() == null)) {
            bindParentUser(user, inviteCode);
        }
        
        user = ensureUserDefaults(user, request);
        
        // 生成Token
        String token = appTokenService.generateToken(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        
        return success(result);
    }
    
    /**
     * 绑定上级用户
     */
    private void bindParentUser(AppUser user, String inviteCode) {
        try {
            Long parentId = Long.parseLong(inviteCode);
            AppUser parentUser = appUserService.selectAppUserById(parentId);
            if (parentUser != null && !parentUser.getId().equals(user.getId())) {
                AppUser updateUser = new AppUser();
                updateUser.setId(user.getId());
                updateUser.setParentId(parentId);
                updateUser.setBindTime(new java.util.Date());
                appUserService.updateAppUser(updateUser);
                user.setParentId(parentId);
                user.setBindTime(updateUser.getBindTime());
                distributionRewardService.rewardInviteSuccess(parentId, user.getId());
            }
        } catch (NumberFormatException e) {
            // 如果不是数字ID，尝试通过邀请码查找
            AppUser parentUser = appUserService.selectAppUserByInviteCode(inviteCode);
            if (parentUser != null && !parentUser.getId().equals(user.getId())) {
                AppUser updateUser = new AppUser();
                updateUser.setId(user.getId());
                updateUser.setParentId(parentUser.getId());
                updateUser.setBindTime(new java.util.Date());
                appUserService.updateAppUser(updateUser);
                user.setParentId(parentUser.getId());
                user.setBindTime(updateUser.getBindTime());
                distributionRewardService.rewardInviteSuccess(parentUser.getId(), user.getId());
            }
        }
    }

    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody AppUser user) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        // 检查手机号是否已存在
        AppUser existingUser = appUserService.selectAppUserByPhone(user.getPhone());
        if (existingUser != null) {
            return error("该手机号已注册");
        }
        
        int result = appUserService.insertAppUser(user);
        
        if (result > 0) {
            user = ensureUserDefaults(user, request);
            // 生成Token
            String token = appTokenService.generateToken(user);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return success(data);
        }
        
        return error("注册失败");
    }

    /**
     * 获取当前登录用户信息
     * POST /api/auth/info
     */
    @PostMapping("/info")
    public AjaxResult getInfo() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        // 从请求属性中获取当前用户（由MyTokenInterceptor设置）
        Object userObj = request.getAttribute("currentUser");
        if (userObj instanceof AppUser) {
            AppUser user = (AppUser) userObj;
            return success(ensureUserDefaults(user, request));
        }
        return error("未登录");
    }

    /**
     * 更新当前用户资料（昵称 / 头像）
     * POST /api/auth/updateProfile
     */
    @PostMapping("/updateProfile")
    public AjaxResult updateProfile(@RequestBody Map<String, Object> body) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        Object userObj = request.getAttribute("currentUser");
        if (!(userObj instanceof AppUser)) {
            return error("未登录");
        }
        AppUser current = (AppUser) userObj;
        String nickname = body.get("nickname") == null ? null : String.valueOf(body.get("nickname")).trim();
        String avatar = body.get("avatar") == null ? null : String.valueOf(body.get("avatar")).trim();

        AppUser upd = new AppUser();
        upd.setId(current.getId());
        boolean changed = false;
        if (StringUtils.isNotBlank(nickname)) {
            upd.setNickname(nickname);
            changed = true;
        }
        if (StringUtils.isNotBlank(avatar)) {
            upd.setAvatar(avatar);
            changed = true;
        }
        if (!changed) {
            return error("没有可更新的内容");
        }
        appUserService.updateAppUser(upd);
        AppUser fresh = appUserService.selectAppUserById(current.getId());
        return success(ensureUserDefaults(fresh, request));
    }

    /**
     * 刷新Token
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public AjaxResult refresh() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        // 从请求属性中获取当前用户
        Object userObj = request.getAttribute("currentUser");
        if (userObj instanceof AppUser) {
            AppUser user = (AppUser) userObj;
            String newToken = appTokenService.generateToken(user);
            Map<String, Object> result = new HashMap<>();
            result.put("token", newToken);
            result.put("user", user);
            return success(result);
        }
        return error("未登录");
    }

    private AppUser ensureUserDefaults(AppUser user, HttpServletRequest request) {
        if (user == null) {
            return null;
        }
        boolean needUpdate = false;
        AppUser updateUser = new AppUser();
        updateUser.setId(user.getId());

        if (appUserConstants.shouldUseDefaultAvatar(user.getAvatar())) {
            user.setAvatar(appUserConstants.getDefaultAvatar());
            updateUser.setAvatar(user.getAvatar());
            needUpdate = true;
        }
        if (StringUtils.isBlank(user.getNickname()) && StringUtils.isNotBlank(user.getPhone())) {
            user.setNickname(user.getPhone());
            updateUser.setNickname(user.getNickname());
            needUpdate = true;
        }
        if (StringUtils.isBlank(user.getPidQrcode()) && user.getId() != null) {
            user.setPidQrcode(buildUserQrCodeUrl(user, request));
            updateUser.setPidQrcode(user.getPidQrcode());
            needUpdate = true;
        }
        if (needUpdate) {
            appUserService.updateAppUser(updateUser);
        }
        return user;
    }

    private String buildBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        boolean defaultPort = ("http".equalsIgnoreCase(scheme) && serverPort == 80)
            || ("https".equalsIgnoreCase(scheme) && serverPort == 443);
        return scheme + "://" + serverName + (defaultPort ? "" : ":" + serverPort);
    }

    private String buildUserQrCodeUrl(AppUser user, HttpServletRequest request) {
        try {
            String baseUrl = normalizeBaseUrl(StringUtils.isNotBlank(h5Domain) ? h5Domain.trim() : buildBaseUrl(request));
            return AppUserQrCodeUtils.generateDistributionQrCode(baseUrl, user.getId());
        } catch (Exception e) {
            return null;
        }
    }

    private String normalizeBaseUrl(String url) {
        return StringUtils.removeEnd(StringUtils.trimToEmpty(url), "/");
    }

    private String buildDistributionUrl(String baseUrl, Long userId) {
        return AppUserQrCodeUtils.buildDistributionUrl(baseUrl, userId);
    }
}
