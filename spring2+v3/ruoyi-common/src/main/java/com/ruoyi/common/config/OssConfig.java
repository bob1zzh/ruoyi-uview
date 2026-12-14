package com.ruoyi.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;

/**
 * OSS配置类
 * 
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "oss")
public class OssConfig
{
    /** OSS开关 */
    private boolean enabled;

    /** OSS类型: aliyun / tencent */
    private String type;

    /** 分片上传配置 */
    private MultipartConfig multipart = new MultipartConfig();

    /** 阿里云OSS配置 */
    private AliyunOssConfig aliyun;

    /** 腾讯云COS配置 */
    private TencentCosConfig tencent;

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public boolean isAliyun()
    {
        return "aliyun".equalsIgnoreCase(type);
    }

    public boolean isTencent()
    {
        return "tencent".equalsIgnoreCase(type) || "cos".equalsIgnoreCase(type);
    }

    public MultipartConfig getMultipart()
    {
        return multipart;
    }

    public void setMultipart(MultipartConfig multipart)
    {
        this.multipart = multipart;
    }

    public AliyunOssConfig getAliyun()
    {
        return aliyun;
    }

    public void setAliyun(AliyunOssConfig aliyun)
    {
        this.aliyun = aliyun;
    }

    public TencentCosConfig getTencent()
    {
        return tencent;
    }

    public void setTencent(TencentCosConfig tencent)
    {
        this.tencent = tencent;
    }

    /** 当前存储类型的访问前缀 */
    public String getUrlPrefix()
    {
        if (isTencent() && tencent != null)
        {
            return tencent.getUrlPrefix();
        }
        if (isAliyun() && aliyun != null)
        {
            return aliyun.getUrlPrefix();
        }
        return "";
    }

    /** 当前存储类型的 Bucket */
    public String getBucketName()
    {
        if (isTencent() && tencent != null)
        {
            return tencent.getBucketName();
        }
        if (isAliyun() && aliyun != null)
        {
            return aliyun.getBucketName();
        }
        return null;
    }

    /**
     * 分片上传配置
     */
    public static class MultipartConfig
    {
        /** 是否启用分片上传 */
        private boolean enabled = true;

        /** 触发分片的阈值（MB） */
        private long threshold = 10;

        /** 单片大小（MB） */
        private long partSize = 5;

        /** 分片并发线程数 */
        private int taskNum = 3;

        public boolean isEnabled()
        {
            return enabled;
        }

        public void setEnabled(boolean enabled)
        {
            this.enabled = enabled;
        }

        public long getThreshold()
        {
            return threshold;
        }

        public void setThreshold(long threshold)
        {
            this.threshold = threshold;
        }

        public long getPartSize()
        {
            return partSize;
        }

        public void setPartSize(long partSize)
        {
            this.partSize = partSize;
        }

        public int getTaskNum()
        {
            return taskNum;
        }

        public void setTaskNum(int taskNum)
        {
            this.taskNum = taskNum;
        }

        /** 阈值字节数 */
        public long getThresholdBytes()
        {
            return Math.max(threshold, 1) * 1024L * 1024L;
        }

        /** 分片字节数（至少 100KB） */
        public long getPartSizeBytes()
        {
            long bytes = Math.max(partSize, 1) * 1024L * 1024L;
            return Math.max(bytes, 100L * 1024L);
        }
    }

    /**
     * 阿里云OSS配置属性
     */
    public static class AliyunOssConfig
    {
        /** 端点 */
        private String endpoint;

        /** AccessKeyId */
        private String accessKeyId;

        /** AccessKeySecret */
        private String accessKeySecret;

        /** Bucket名称 */
        private String bucketName;

        /** URL前缀 */
        private String urlPrefix;

        public String getEndpoint()
        {
            return endpoint;
        }

        public void setEndpoint(String endpoint)
        {
            this.endpoint = endpoint;
        }

        public String getAccessKeyId()
        {
            return accessKeyId;
        }

        public void setAccessKeyId(String accessKeyId)
        {
            this.accessKeyId = accessKeyId;
        }

        public String getAccessKeySecret()
        {
            return accessKeySecret;
        }

        public void setAccessKeySecret(String accessKeySecret)
        {
            this.accessKeySecret = accessKeySecret;
        }

        public String getBucketName()
        {
            return bucketName;
        }

        public void setBucketName(String bucketName)
        {
            this.bucketName = bucketName;
        }

        public String getUrlPrefix()
        {
            return urlPrefix;
        }

        public void setUrlPrefix(String urlPrefix)
        {
            this.urlPrefix = urlPrefix;
        }
    }

    /**
     * 腾讯云COS配置属性
     */
    public static class TencentCosConfig
    {
        /** 地域，如 ap-guangzhou */
        private String region;

        /** SecretId */
        private String secretId;

        /** SecretKey */
        private String secretKey;

        /** Bucket名称 */
        private String bucketName;

        /** URL前缀 */
        private String urlPrefix;

        public String getRegion()
        {
            return region;
        }

        public void setRegion(String region)
        {
            this.region = region;
        }

        public String getSecretId()
        {
            return secretId;
        }

        public void setSecretId(String secretId)
        {
            this.secretId = secretId;
        }

        public String getSecretKey()
        {
            return secretKey;
        }

        public void setSecretKey(String secretKey)
        {
            this.secretKey = secretKey;
        }

        public String getBucketName()
        {
            return bucketName;
        }

        public void setBucketName(String bucketName)
        {
            this.bucketName = bucketName;
        }

        public String getUrlPrefix()
        {
            return urlPrefix;
        }

        public void setUrlPrefix(String urlPrefix)
        {
            this.urlPrefix = urlPrefix;
        }
    }

    /**
     * 创建阿里云 OSS 客户端（type=aliyun 且 enabled=true）
     */
    @Bean(destroyMethod = "shutdown")
	@ConditionalOnExpression("${oss.enabled:false} && '${oss.type}' == 'aliyun'")
    public OSS ossClient()
    {
        if (aliyun == null)
        {
            return null;
        }
        ClientBuilderConfiguration conf = new ClientBuilderConfiguration();
        conf.setConnectionTimeout(60 * 1000);
        conf.setSocketTimeout(10 * 60 * 1000);
        conf.setMaxConnections(200);
        return new OSSClientBuilder().build(
                aliyun.getEndpoint(),
                aliyun.getAccessKeyId(),
                aliyun.getAccessKeySecret(),
                conf
        );
    }

    /**
     * 创建腾讯云 COS 客户端（type=tencent/cos 且 enabled=true）
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression("${oss.enabled:false} && ('${oss.type}' == 'tencent' || '${oss.type}' == 'cos')")
    public COSClient cosClient()
    {
        if (tencent == null)
        {
            return null;
        }
        COSCredentials cred = new BasicCOSCredentials(tencent.getSecretId(), tencent.getSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(tencent.getRegion()));
        clientConfig.setConnectionTimeout(60 * 1000);
        clientConfig.setSocketTimeout(10 * 60 * 1000);
        return new COSClient(cred, clientConfig);
    }
}
