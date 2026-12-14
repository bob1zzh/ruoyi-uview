package com.ruoyi.common.utils.sf;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.config.SfProperties;
import com.ruoyi.common.utils.uuid.IdUtils;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.URLUtil;

/**
 * 顺丰快递工具类
 * 
 * @author ruoyi
 */
@Component
public class SfLogisticsUtils
{
    @Autowired
    private SfProperties sfProperties;

    /**
     * 查询快递轨迹
     * 
     * @param trackingNumber 快递单号
     * @param phone 手机号后四位 (顺丰查询轨迹通常需要收寄方手机号后四位校验)
     * @return 轨迹详情
     */
    public String queryTracking(String trackingNumber, String phone)
    {
        // 1. 准备业务数据
        Map<String, Object> msgDataMap = new HashMap<>();
        msgDataMap.put("trackingType", 1); // 1: 根据运单号查询
        msgDataMap.put("trackingNumber", trackingNumber);
        msgDataMap.put("checkPhoneNo", phone); // 收寄方手机号后四位

        String msgData = JSON.toJSONString(msgDataMap);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String serviceCode = "EXP_RECE_SEARCH_ROUTES";
        String requestId = IdUtils.fastSimpleUUID();

        // 2. 生成签名 (msgDigest)
        // 签名算法：Base64(MD5(UrlEncode(msgData + timestamp + checkWord)))
        String originStr = URLUtil.encodeAll(msgData + timestamp + sfProperties.getCheckWord());
        String msgDigest = Base64.encode(DigestUtil.md5(originStr));

        // 3. 组装请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("partnerID", sfProperties.getPartnerId());
        params.put("requestID", requestId);
        params.put("serviceCode", serviceCode);
        params.put("timestamp", timestamp);
        params.put("msgData", msgData);
        params.put("msgDigest", msgDigest);

        // 4. 发送请求
        try
        {
            String result = HttpUtil.post(sfProperties.getRequestUrl(), params);
            return result;
        }
        catch (Exception e)
        {
            return "{\"apiResponseID\":\"" + requestId + "\",\"apiResultCode\":\"ERROR\",\"apiErrorMsg\":\"" + e.getMessage() + "\"}";
        }
    }
}
