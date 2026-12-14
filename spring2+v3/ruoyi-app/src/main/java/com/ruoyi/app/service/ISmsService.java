package com.ruoyi.app.service;

/**
 * 短信服务接口
 */
public interface ISmsService {
    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @return 是否发送成功
     */
    boolean sendSmsCode(String phone);

    /**
     * 校验验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否校验通过
     */
    boolean verifySmsCode(String phone, String code);
}
