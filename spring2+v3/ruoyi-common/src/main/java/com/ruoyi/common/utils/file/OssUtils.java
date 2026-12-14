package com.ruoyi.common.utils.file;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.UploadFileRequest;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.transfer.TransferManager;
import com.qcloud.cos.transfer.TransferManagerConfiguration;
import com.ruoyi.common.config.OssConfig;
import com.ruoyi.common.config.OssConfig.MultipartConfig;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;

/**
 * OSS工具类（支持阿里云 OSS / 腾讯云 COS）
 * 
 * @author ruoyi
 */
@Component
@ConditionalOnProperty(prefix = "oss", name = "enabled", havingValue = "true")
public class OssUtils
{
    private static final Logger log = LoggerFactory.getLogger(OssUtils.class);

    @Autowired(required = false)
    private OSS ossClient;

    @Autowired(required = false)
    private COSClient cosClient;

    @Autowired
    private OssConfig ossConfig;

    /**
     * 上传文件到OSS（超过阈值自动分片）
     *
     * @param file 上传的文件
     * @return 文件在OSS中的完整URL
     * @throws IOException IO异常
     */
    public String upload(MultipartFile file) throws IOException
    {
        String fileName = extractFilename(file);
        MultipartConfig multipart = ossConfig.getMultipart();
        long size = file.getSize();
        if (multipart != null && multipart.isEnabled() && size >= multipart.getThresholdBytes())
        {
            log.info("OSS分片上传: type={}, file={}, size={}MB, partSize={}MB, taskNum={}",
                    ossConfig.getType(), fileName, size / 1024 / 1024, multipart.getPartSize(), multipart.getTaskNum());
            return multipartUpload(file, fileName);
        }
        return upload(file.getInputStream(), fileName, size);
    }

    /**
     * 上传文件到OSS（简单上传）
     *
     * @param inputStream 文件输入流
     * @param fileName 文件名
     * @return 文件在OSS中的完整URL
     */
    public String upload(InputStream inputStream, String fileName)
    {
        return upload(inputStream, fileName, -1);
    }

    private String upload(InputStream inputStream, String fileName, long contentLength)
    {
        if (ossConfig.isAliyun())
        {
            String bucketName = ossConfig.getBucketName();
            ossClient.putObject(bucketName, fileName, inputStream);
            return buildUrl(fileName);
        }
        if (ossConfig.isTencent())
        {
            ObjectMetadata metadata = new ObjectMetadata();
            if (contentLength >= 0)
            {
                metadata.setContentLength(contentLength);
            }
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(), fileName, inputStream, metadata);
            cosClient.putObject(putObjectRequest);
            return buildUrl(fileName);
        }
        throw new IllegalStateException("未支持的 OSS 类型: " + ossConfig.getType());
    }

    /**
     * 分片上传（落盘后由 SDK 并发分片上传）
     */
    private String multipartUpload(MultipartFile file, String fileName) throws IOException
    {
        MultipartConfig multipart = ossConfig.getMultipart();
        File tempFile = Files.createTempFile("oss-multipart-", ".tmp").toFile();
        try
        {
            file.transferTo(tempFile);
            if (ossConfig.isAliyun())
            {
                return aliyunMultipartUpload(tempFile, fileName, multipart);
            }
            if (ossConfig.isTencent())
            {
                return tencentMultipartUpload(tempFile, fileName, multipart);
            }
            throw new IllegalStateException("未支持的 OSS 类型: " + ossConfig.getType());
        }
        catch (Throwable e)
        {
            throw new IOException("OSS分片上传失败: " + e.getMessage(), e);
        }
        finally
        {
            if (!tempFile.delete())
            {
                tempFile.deleteOnExit();
            }
            File checkpoint = new File(tempFile.getAbsolutePath() + ".ucp");
            if (checkpoint.exists() && !checkpoint.delete())
            {
                checkpoint.deleteOnExit();
            }
        }
    }

    private String aliyunMultipartUpload(File tempFile, String fileName, MultipartConfig multipart) throws Throwable
    {
        String bucketName = ossConfig.getBucketName();
        UploadFileRequest uploadFileRequest = new UploadFileRequest(bucketName, fileName);
        uploadFileRequest.setUploadFile(tempFile.getAbsolutePath());
        uploadFileRequest.setPartSize(multipart.getPartSizeBytes());
        uploadFileRequest.setTaskNum(Math.max(multipart.getTaskNum(), 1));
        uploadFileRequest.setEnableCheckpoint(true);
        ossClient.uploadFile(uploadFileRequest);
        return buildUrl(fileName);
    }

    private String tencentMultipartUpload(File tempFile, String fileName, MultipartConfig multipart) throws Exception
    {
        TransferManager transferManager = new TransferManager(cosClient);
        TransferManagerConfiguration transferConfig = new TransferManagerConfiguration();
        transferConfig.setMultipartUploadThreshold(multipart.getThresholdBytes());
        transferConfig.setMinimumUploadPartSize(multipart.getPartSizeBytes());
        transferManager.setConfiguration(transferConfig);
        try
        {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(), fileName, tempFile);
            transferManager.upload(putObjectRequest).waitForUploadResult();
            return buildUrl(fileName);
        }
        finally
        {
            transferManager.shutdownNow(false);
        }
    }

    /**
     * 删除OSS中的文件
     *
     * @param fileUrl 文件URL
     */
    public void delete(String fileUrl)
    {
        String urlPrefix = normalizePrefix(ossConfig.getUrlPrefix());
        String key = fileUrl.replace(urlPrefix + "/", "");
        String bucketName = ossConfig.getBucketName();
        if (ossConfig.isAliyun())
        {
            ossClient.deleteObject(bucketName, key);
            return;
        }
        if (ossConfig.isTencent())
        {
            cosClient.deleteObject(bucketName, key);
            return;
        }
        throw new IllegalStateException("未支持的 OSS 类型: " + ossConfig.getType());
    }

    private String buildUrl(String fileName)
    {
        return normalizePrefix(ossConfig.getUrlPrefix()) + "/" + fileName;
    }

    private String normalizePrefix(String urlPrefix)
    {
        if (urlPrefix != null && urlPrefix.endsWith("/"))
        {
            return urlPrefix.substring(0, urlPrefix.length() - 1);
        }
        return urlPrefix;
    }

    /**
     * 编码文件名(UUID + 后缀)
     */
    private String extractFilename(MultipartFile file)
    {
        String extension = FileUploadUtils.getExtension(file);
        return StringUtils.format("{}.{}", IdUtils.fastSimpleUUID(), extension);
    }
}
