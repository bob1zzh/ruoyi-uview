package com.ruoyi.app.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 系统配置表 app_config
 *
 * @author ruoyi
 */
public class AppConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 配置ID（1用户协议，2隐私协议，3关于我们） */
    private Integer id;

    /** 标题 */
    private String title;

    /** 富文本内容 */
    private String content;

    public Integer getId()
    {
        return id;
    }

    public void setId(Integer id)
    {
        this.id = id;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    @Override
    public String toString()
    {
        return "AppConfig{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}