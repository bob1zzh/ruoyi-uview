package com.ruoyi.common.core.page;

import javax.servlet.http.HttpServletRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpHelper;

/**
 * 表格数据处理
 * 
 * @author ruoyi
 */
public class TableSupport
{
    /**
     * 当前记录起始索引
     */
    public static final String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static final String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static final String IS_ASC = "isAsc";

    /**
     * 分页参数合理化
     */
    public static final String REASONABLE = "reasonable";

    /**
     * 封装分页对象
     * <p>
     * 优先读取 Query/Form 参数（管理端 GET 列表）；
     * 若不存在，再从 JSON Body 读取（App 管理端 POST + @RequestBody）。
     * </p>
     */
    public static PageDomain getPageDomain()
    {
        String pageNum = ServletUtils.getParameter(PAGE_NUM);
        String pageSize = ServletUtils.getParameter(PAGE_SIZE);
        String orderByColumn = ServletUtils.getParameter(ORDER_BY_COLUMN);
        String isAsc = ServletUtils.getParameter(IS_ASC);
        String reasonable = ServletUtils.getParameter(REASONABLE);

        // Query/Form 无分页参数时，兼容从 JSON Body 读取
        if (StringUtils.isEmpty(pageNum) && StringUtils.isEmpty(pageSize))
        {
            JSONObject body = readJsonBody();
            if (body != null)
            {
                if (body.get(PAGE_NUM) != null)
                {
                    pageNum = Convert.toStr(body.get(PAGE_NUM));
                }
                if (body.get(PAGE_SIZE) != null)
                {
                    pageSize = Convert.toStr(body.get(PAGE_SIZE));
                }
                if (StringUtils.isEmpty(orderByColumn) && body.get(ORDER_BY_COLUMN) != null)
                {
                    orderByColumn = Convert.toStr(body.get(ORDER_BY_COLUMN));
                }
                if (StringUtils.isEmpty(isAsc) && body.get(IS_ASC) != null)
                {
                    isAsc = Convert.toStr(body.get(IS_ASC));
                }
                if (StringUtils.isEmpty(reasonable) && body.get(REASONABLE) != null)
                {
                    reasonable = Convert.toStr(body.get(REASONABLE));
                }
            }
        }

        PageDomain pageDomain = new PageDomain();
        pageDomain.setPageNum(Convert.toInt(pageNum, 1));
        pageDomain.setPageSize(Convert.toInt(pageSize, 10));
        pageDomain.setOrderByColumn(orderByColumn);
        pageDomain.setIsAsc(isAsc);
        pageDomain.setReasonable(Convert.toBool(reasonable, null));
        return pageDomain;
    }

    public static PageDomain buildPageRequest()
    {
        return getPageDomain();
    }

    /**
     * 读取可重复的 JSON 请求体（依赖 RepeatedlyRequestWrapper）
     */
    private static JSONObject readJsonBody()
    {
        try
        {
            HttpServletRequest request = ServletUtils.getRequest();
            if (request == null)
            {
                return null;
            }
            String contentType = request.getContentType();
            if (StringUtils.isEmpty(contentType)
                    || !StringUtils.startsWithIgnoreCase(contentType, "application/json"))
            {
                return null;
            }
            String body = HttpHelper.getBodyString(request);
            if (StringUtils.isEmpty(body) || !body.trim().startsWith("{"))
            {
                return null;
            }
            return JSON.parseObject(body);
        }
        catch (Exception e)
        {
            return null;
        }
    }
}
