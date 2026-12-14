package com.ruoyi.app.controller;

import java.text.SimpleDateFormat;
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
import com.ruoyi.app.domain.AppNotice;
import com.ruoyi.app.service.IAppNoticeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 公告表 前端控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/notice")
@MyToken(required = false)
public class AppNoticeController extends BaseController
{
    @Autowired
    private IAppNoticeService appNoticeService;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 查询公告列表（仅启用，仅返回 id、title）
     */
    @PostMapping("/noticeList")
    public Map<String, Object> noticeList(@RequestBody(required = false) Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "操作成功");

        AppNotice query = new AppNotice();
        if (params != null && params.get("status") != null) {
            query.setStatus(Integer.valueOf(String.valueOf(params.get("status"))));
        }
        List<AppNotice> list = appNoticeService.selectAppNoticeList(query);

        List<Map<String, Object>> result = list.stream()
            .map(this::toNoticeListItem)
            .filter(item -> item.get("title") != null && !((String) item.get("title")).isEmpty())
            .collect(Collectors.toList());

        response.put("data", result);
        return response;
    }

    /**
     * 查询公告列表（分页，后台管理用）
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AppNotice appNotice)
    {
        startPage();
        List<AppNotice> list = appNoticeService.selectAppNoticeList(appNotice);
        return getDataTable(list);
    }

    /**
     * 获取公告详情（id、title、content、createTime）
     */
    @PostMapping("/noticeInfo")
    public Map<String, Object> getInfo(@RequestBody Map<String, Object> params)
    {
        Map<String, Object> response = new HashMap<>();

        Long id = parseLong(params.get("id"));
        if (id == null) {
            response.put("code", 400);
            response.put("msg", "id不能为空");
            return response;
        }

        AppNotice notice = appNoticeService.selectAppNoticeById(id);
        if (notice == null) {
            response.put("code", 404);
            response.put("msg", "公告不存在");
            return response;
        }

        response.put("code", 200);
        response.put("msg", "操作成功");
        response.put("data", toNoticeDetail(notice));
        return response;
    }

    /**
     * 获取公告详细信息（后台管理用）
     */
    @PostMapping("/info")
    public AjaxResult getInfo(@RequestBody AppNotice appNotice)
    {
        return AjaxResult.success(appNoticeService.selectAppNoticeById(appNotice.getId()));
    }

    /**
     * 新增公告
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppNotice appNotice)
    {
        return toAjax(appNoticeService.insertAppNotice(appNotice));
    }

    /**
     * 修改公告
     */
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody AppNotice appNotice)
    {
        return toAjax(appNoticeService.updateAppNotice(appNotice));
    }

    /**
     * 删除公告
     */
    @PostMapping("/remove")
    public AjaxResult remove(@RequestBody Long[] ids)
    {
        return toAjax(appNoticeService.deleteAppNoticeByIds(ids));
    }

    private Map<String, Object> toNoticeListItem(AppNotice notice) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", notice.getId());
        item.put("title", notice.getTitle());
        return item;
    }

    private Map<String, Object> toNoticeDetail(AppNotice notice) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", notice.getId());
        detail.put("title", notice.getTitle());
        detail.put("content", notice.getContent());
        detail.put("createTime", notice.getCreatedAt() != null ? dateFormat.format(notice.getCreatedAt()) : "");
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
