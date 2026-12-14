package com.ruoyi.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 顺丰快递配置 (丰桥平台)
 * 
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "sf")
public class SfProperties
{
    /** 顾客编码 (partnerID) */
    private String partnerId;

    /** 校验码 (checkWord) */
    private String checkWord;

    /** 请求地址 */
    private String requestUrl;

    public String getPartnerId()
    {
        return partnerId;
    }

    public void setPartnerId(String partnerId)
    {
        this.partnerId = partnerId;
    }

    public String getCheckWord()
    {
        return checkWord;
    }

    public void setCheckWord(String checkWord)
    {
        this.checkWord = checkWord;
    }

    public String getRequestUrl()
    {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl)
    {
        this.requestUrl = requestUrl;
    }
}
