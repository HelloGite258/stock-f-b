package com.game.brazil.common;

import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.webapp}")
    private String uploadWebapp;

    public String saveFileLocal(MultipartFile file) {
        try {
            // 限制为 1MB (1024 * 1024 bytes)
            long maxLimit = 1024 * 1024;
            // 限制后缀
            List<String> allowedExtensions = Arrays.asList("jpg", "jpeg", "png", "gif");
            if (file.getSize() > maxLimit) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR4020);
            }
            // 获取文件类型必须为 "image/png"
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR4021);
            }

            //获取文件名称
            String fileName = file.getOriginalFilename();
            if (fileName == null || StringUtils.isEmpty(fileName)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR4021);
            }

            //获取后缀
            String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            if (!allowedExtensions.contains(extension)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR4021);
            }
            // 1. 确定存储目录
            File targetDir = new File(uploadPath);
            if (!targetDir.exists()) {
                // 自动创建多级目录
                targetDir.mkdirs();
            }
            // 2. 生成唯一文件名 (防止同名覆盖)
            String newFileName = UUID.randomUUID().toString().replaceAll("-", "") + "." + extension;
            // 3. 构建最终存储对象
            File desc = new File(targetDir.getAbsolutePath() + File.separator + newFileName);
            // 4. 执行存储
            file.transferTo(desc);
            // 返回存储后的相对路径或文件名
            return uploadWebapp + newFileName;
        } catch (IOException e) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4022); // 需在错误枚举定义
        }
    }
}
