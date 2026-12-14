package com.ruoyi.app.service.impl;

import com.aliyun.teaopenapi.models.Config;
import com.ruoyi.app.config.SmsProperties;
import com.ruoyi.app.service.ISmsService;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现类（支持阿里云和腾讯云）
 */
@Service
public class SmsServiceImpl implements ISmsService {
    private static final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private SmsProperties smsProperties;

    // 验证码有效期（分钟）
    private static final int SMS_EXPIRE_TIME = 5;
    // 验证码缓存前缀
    private static final String SMS_CODE_PREFIX = "sms_code:";

    @Override
    public boolean sendSmsCode(String phone) {
        if (StringUtils.isEmpty(phone)) {
            return false;
        }

        // 1. 生成 6 位随机验证码
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        log.info("手机号: {}, 生成验证码: {}", phone, code);

        // 2. 将验证码存入 Redis，设置有效期
        redisCache.setCacheObject(SMS_CODE_PREFIX + phone, code, SMS_EXPIRE_TIME, TimeUnit.MINUTES);

        // 3. 根据配置类型调用对应的短信供应商
        boolean sendResult = false;
        try {
            if ("aliyun".equalsIgnoreCase(smsProperties.getType())) {
                sendResult = sendAliyunSms(phone, code);
            } else if ("tencent".equalsIgnoreCase(smsProperties.getType())) {
                sendResult = sendTencentSms(phone, code);
            } else {
                log.warn("未配置有效的短信供应商类型: {}", smsProperties.getType());
                // 模拟环境可以默认返回成功
                sendResult = true;
            }
        } catch (Exception e) {
            log.error("发送短信异常: ", e);
        }

        return sendResult;
    }

    /**
     * 阿里云短信发送
     */
    private boolean sendAliyunSms(String phone, String code) throws Exception {
        SmsProperties.Aliyun aliyun = smsProperties.getAliyun();
        Config config = new Config()
                .setAccessKeyId(aliyun.getAccessKeyId())
                .setAccessKeySecret(aliyun.getAccessKeySecret());
        config.endpoint = "dysmsapi.aliyuncs.com";
        
        com.aliyun.dysmsapi20170525.Client client = new com.aliyun.dysmsapi20170525.Client(config);
        com.aliyun.dysmsapi20170525.models.SendSmsRequest sendSmsRequest = new com.aliyun.dysmsapi20170525.models.SendSmsRequest()
                .setPhoneNumbers(phone)
                .setSignName(aliyun.getSignName())
                .setTemplateCode(aliyun.getTemplateCode())
                .setTemplateParam("{\"code\":\"" + code + "\"}");
        
        com.aliyun.dysmsapi20170525.models.SendSmsResponse response = client.sendSms(sendSmsRequest);
        boolean success = "OK".equalsIgnoreCase(response.body.code);
        if (!success) {
            log.error("阿里云短信发送失败: {}, 原因: {}", phone, response.body.message);
        }
        return success;
    }

    /**
     * 腾讯云短信发送
     */
    private boolean sendTencentSms(String phone, String code) throws Exception {
        SmsProperties.Tencent tencent = smsProperties.getTencent();
        Credential cred = new Credential(tencent.getSecretId(), tencent.getSecretKey());
        
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setEndpoint("sms.tencentcloudapi.com");
        
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setHttpProfile(httpProfile);
        
        SmsClient client = new SmsClient(cred, "ap-guangzhou", clientProfile);
        com.tencentcloudapi.sms.v20210111.models.SendSmsRequest req = new com.tencentcloudapi.sms.v20210111.models.SendSmsRequest();
        
        req.setSmsSdkAppId(tencent.getSdkAppId());
        req.setSignName(tencent.getSignName());
        req.setTemplateId(tencent.getTemplateId());
        req.setPhoneNumberSet(new String[]{"+86" + phone});
        req.setTemplateParamSet(new String[]{code});
        
        com.tencentcloudapi.sms.v20210111.models.SendSmsResponse res = client.SendSms(req);
        boolean success = res.getSendStatusSet() != null && res.getSendStatusSet().length > 0 
                && "Ok".equalsIgnoreCase(res.getSendStatusSet()[0].getCode());
        
        if (!success) {
            log.error("腾讯云短信发送失败: {}, 原因: {}", phone, res.getSendStatusSet()[0].getMessage());
        }
        return success;
    }

    @Override
    public boolean verifySmsCode(String phone, String code) {
        if (StringUtils.isEmpty(phone) || StringUtils.isEmpty(code)) {
            return false;
        }

        String cacheCode = redisCache.getCacheObject(SMS_CODE_PREFIX + phone);
        if (StringUtils.isNotEmpty(cacheCode) && cacheCode.equals(code)) {
            redisCache.deleteObject(SMS_CODE_PREFIX + phone);
            return true;
        }

        return false;
    }
}
