package com.ruoyi.app.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.domain.AppBanner;
import com.ruoyi.app.service.IAppBannerService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 轮播图表 前端控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/banner")
@MyToken(required = false)
public class AppBannerController extends BaseController
{
    @Autowired
    private IAppBannerService appBannerService;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 查询轮播图列表
     */
    @PostMapping("/bannerList")
    public Map<String, Object> bannerList(@RequestBody Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "操作成功");

        Long id = params.containsKey("id") ? ((Number) params.get("id")).longValue() : null;

        List<AppBanner> list;
        if (id != null) {
            AppBanner banner = appBannerService.selectAppBannerById(id);
            list = new ArrayList<>();
            if (banner != null) {
                list.add(banner);
            }
        } else {
            AppBanner query = new AppBanner();
            query.setStatus(1);
            list = appBannerService.selectAppBannerList(query);
        }

        List<Map<String, Object>> result = list.stream()
            .flatMap(banner -> toBannerItems(banner).stream())
            .collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("list", result);
        data.put("total", result.size());
        response.put("data", data);
        return response;
    }

    /**
     * 查询轮播图列表（分页，后台管理用）
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AppBanner appBanner)
    {
        startPage();
        List<AppBanner> list = appBannerService.selectAppBannerList(appBanner);
        return getDataTable(list);
    }

    /**
     * 获取轮播图详细信息（根据id查询）
     */
    @PostMapping("/bannerInfo")
    public Map<String, Object> getInfo(@RequestBody Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();

        Long id = params.containsKey("id") ? ((Number) params.get("id")).longValue() : null;
        if (id == null) {
            response.put("code", 400);
            response.put("msg", "id不能为空");
            return response;
        }

        AppBanner banner = appBannerService.selectAppBannerById(id);
        if (banner == null) {
            response.put("code", 404);
            response.put("msg", "轮播图不存在");
            return response;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", banner.getId());
        result.put("title", banner.getTitle());
        result.put("image", banner.getImageUrl());
        result.put("sort", banner.getSort());
        result.put("status", banner.getStatus());
        result.put("createTime", banner.getCreatedAt() != null ? dateFormat.format(banner.getCreatedAt()) : null);
        result.put("updateTime", banner.getUpdatedAt() != null ? dateFormat.format(banner.getUpdatedAt()) : null);

        response.put("code", 200);
        response.put("msg", "操作成功");
        response.put("data", result);
        return response;
    }

    /**
     * 获取轮播图详细信息
     */
    @PostMapping("/info")
    public AjaxResult getInfo(@RequestBody AppBanner appBanner)
    {
        return success(appBannerService.selectAppBannerById(appBanner.getId()));
    }

    /**
     * 新增轮播图
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody AppBanner appBanner)
    {
        Map<String, Object> response = new HashMap<>();
        int rows = appBannerService.insertAppBanner(appBanner);
        if (rows > 0) {
            response.put("code", 200);
            response.put("msg", "操作成功");
        } else {
            response.put("code", 500);
            response.put("msg", "操作失败");
        }
        return response;
    }

    /**
     * 修改轮播图
     */
    @PostMapping("/edit")
    public Map<String, Object> edit(@RequestBody AppBanner appBanner)
    {
        Map<String, Object> response = new HashMap<>();
        int rows = appBannerService.updateAppBanner(appBanner);
        if (rows > 0) {
            response.put("code", 200);
            response.put("msg", "操作成功");
        } else {
            response.put("code", 500);
            response.put("msg", "操作失败");
        }
        return response;
    }

    /**
     * 删除轮播图
     */
    @PostMapping("/remove")
    public Map<String, Object> remove(@RequestBody Long[] ids)
    {
        Map<String, Object> response = new HashMap<>();
        int rows = appBannerService.deleteAppBannerByIds(ids);
        if (rows > 0) {
            response.put("code", 200);
            response.put("msg", "操作成功");
        } else {
            response.put("code", 500);
            response.put("msg", "操作失败");
        }
        return response;
    }

    private List<Map<String, Object>> toBannerItems(AppBanner banner)
    {
        String imageUrl = banner.getImageUrl() != null ? banner.getImageUrl().trim() : "";
        if (imageUrl.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(imageUrl.split(","))
            .map(String::trim)
            .filter(image -> !image.isEmpty())
            .map(image -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", banner.getId());
                item.put("image", image);
                return item;
            })
            .collect(Collectors.toList());
    }
}
