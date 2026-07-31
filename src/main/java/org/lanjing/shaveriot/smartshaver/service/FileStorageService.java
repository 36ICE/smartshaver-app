package org.lanjing.shaveriot.smartshaver.service;

import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 本地磁盘文件存储。
 * <p>
 * 文件保存到 {@code shaver.upload.dir}/{category}/{yyyy}/{filename}，
 * 返回相对路径 {@code /uploads/{category}/{yyyy}/{filename}}。
 */
@Service
public class FileStorageService {

    @Value("${shaver.upload.dir}")
    private String uploadDir;

    @Value("${shaver.url-prefix}")
    private String urlPrefix;

    /** 录音允许的扩展名 */
    private static final Set<String> RECORD_EXT = new HashSet<>(
            Arrays.asList("mp3", "m4a", "aac", "wav"));

    /** 图片 / 动画允许的扩展名 */
    private static final Set<String> IMAGE_EXT = new HashSet<>(
            Arrays.asList("png", "jpg", "jpeg", "gif", "webp"));

    /** 录音最大 10MB */
    private static final long RECORD_MAX = 10L * 1024 * 1024;

    /** 图片最大 5MB */
    private static final long IMAGE_MAX = 5L * 1024 * 1024;

    @PostConstruct
    public void init() {
        File dir = new File(uploadDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("无法创建上传目录: " + dir.getAbsolutePath());
        }
    }

    /**
     * 保存录音文件。
     *
     * @return 相对路径
     */
    public String storeRecord(MultipartFile file) {
        return store(file, "record", RECORD_EXT, RECORD_MAX);
    }

    /**
     * 保存图片 / 动画素材文件。
     *
     * @param category 子目录，建议 image 或 animation
     * @return 相对路径
     */
    public String storeImage(MultipartFile file, String category) {
        return store(file, category, IMAGE_EXT, IMAGE_MAX);
    }

    private String store(MultipartFile file, String category, Set<String> allowedExt, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        long size = file.getSize();
        if (size > maxSize) {
            throw new BusinessException(ErrorInfo.COMMON_FILE_TOO_LARGE);
        }
        String originalName = file.getOriginalFilename();
        String ext = extractExtension(originalName);
        if (!allowedExt.contains(ext.toLowerCase())) {
            throw new BusinessException(ErrorInfo.COMMON_FILE_TYPE_NOT_SUPPORT);
        }

        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        // 物理目录: {uploadDir}/{category}/{year}/
        File categoryDir = new File(new File(new File(uploadDir, category), year).getAbsolutePath());
        if (!categoryDir.exists() && !categoryDir.mkdirs()) {
            throw new BusinessException(ErrorInfo.SYS_INTERNAL_ERROR);
        }

        File dest = new File(categoryDir, fileName);
        try {
            file.transferTo(dest.getAbsoluteFile());
        } catch (IOException e) {
            throw new BusinessException(ErrorInfo.SYS_INTERNAL_ERROR);
        }
        // 相对路径: {urlPrefix}/{category}/{year}/{fileName}
        return urlPrefix + "/" + category + "/" + year + "/" + fileName;
    }

    /**
     * 将相对路径解析为磁盘绝对路径，用于删除。
     */
    public File resolve(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return null;
        }
        if (relativePath.startsWith(urlPrefix)) {
            relativePath = relativePath.substring(urlPrefix.length());
        }
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }
        return new File(uploadDir, relativePath);
    }

    /**
     * 删除相对路径对应的磁盘文件。失败不抛异常（仅记录日志）。
     */
    public void deleteQuietly(String relativePath) {
        File file = resolve(relativePath);
        if (file != null && file.exists() && !file.delete()) {
            // 静默忽略
        }
    }

    private String extractExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1) : "";
    }

    /** 获取录音文件允许的扩展名（仅用于文档/调试） */
    public List<String> allowedRecordExt() {
        return Arrays.asList("mp3", "m4a", "aac", "wav");
    }
}
