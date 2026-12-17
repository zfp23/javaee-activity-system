package com.pxxy.activity.util;

import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件工具类：保存上传文件、生成唯一文件名、校验类型与大小
 *
 * @author pxxy
 */
@Component
public class FileUtil {

    /** 允许的图片扩展名 */
    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");

    /** 允许的附件扩展名 */
    private static final List<String> DOC_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "zip");

    /** 上传根目录（磁盘绝对路径） */
    @Value("${file.upload-dir}")
    private String uploadDir;

    /** 单文件大小上限（字节），默认 10MB */
    @Value("${file.max-size:10485760}")
    private long maxSize;

    /**
     * 初始化：将上传目录解析为绝对路径并确保存在
     */
    @PostConstruct
    public void init() {
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            dir = new File(System.getProperty("user.dir"), uploadDir);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.uploadDir = dir.getAbsolutePath();
    }

    /**
     * 保存图片文件（海报/头像等），返回相对访问路径（/upload/xxx）
     */
    public String saveImage(MultipartFile file, String subDir) {
        return save(file, subDir, IMAGE_EXTENSIONS);
    }

    /**
     * 保存附件文件，返回相对访问路径（/upload/xxx）
     */
    public String saveDocument(MultipartFile file, String subDir) {
        return save(file, subDir, DOC_EXTENSIONS);
    }

    /**
     * 保存文件核心逻辑：校验 -> 生成唯一名 -> 落盘 -> 返回访问路径
     */
    private String save(MultipartFile file, String subDir, List<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    "文件大小超过限制（最大 " + (maxSize / 1024 / 1024) + "MB）");
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        if (extension == null || !allowedExtensions.contains(extension.toLowerCase())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(),
                    "不支持的文件类型：" + extension);
        }

        // 按日期分子目录，避免单目录文件过多
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String relativeDir = (subDir == null || subDir.isEmpty() ? "" : subDir + "/") + dateDir;
        File targetDir = new File(uploadDir, relativeDir);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        String newName = UUID.randomUUID().toString().replace("-", "") + "." + extension.toLowerCase();
        File targetFile = new File(targetDir, newName);
        try {
            file.transferTo(targetFile);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "文件保存失败：" + e.getMessage());
        }

        return "/upload/" + relativeDir + "/" + newName;
    }

    /**
     * 删除文件（按相对访问路径删除磁盘文件）
     */
    public void delete(String relativePath) {
        if (relativePath == null || !relativePath.startsWith("/upload/")) {
            return;
        }
        File file = new File(uploadDir, relativePath.substring("/upload/".length()));
        if (file.exists() && file.isFile()) {
            file.delete();
        }
    }

    /**
     * 将相对访问路径（/upload/xxx）解析为磁盘绝对路径
     */
    public String resolvePath(String relativePath) {
        if (relativePath == null || !relativePath.startsWith("/upload/")) {
            return relativePath;
        }
        return new File(uploadDir, relativePath.substring("/upload/".length())).getAbsolutePath();
    }

    /**
     * 获取扩展名（不含点，小写），无扩展名返回 null
     */
    private String getExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return null;
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
