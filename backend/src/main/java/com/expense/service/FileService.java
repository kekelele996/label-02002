package com.expense.service;

import com.expense.util.NotFoundException;
import com.expense.util.ValidationException;
import jakarta.servlet.http.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * 文件服务类
 * 处理凭证图片的上传、下载和删除
 */
public class FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    
    // 上传目录
    private static final String UPLOAD_DIR = "uploads";
    
    // 最大文件大小 5MB
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    // 允许的文件类型
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif");
    
    private final Path uploadPath;
    
    private static FileService instance;

    private FileService() {
        // 初始化上传目录
        this.uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
        try {
            Files.createDirectories(uploadPath);
            logger.info("上传目录初始化完成: {}", uploadPath);
        } catch (IOException e) {
            logger.error("创建上传目录失败", e);
        }
    }

    /**
     * 获取单例实例
     */
    public static synchronized FileService getInstance() {
        if (instance == null) {
            instance = new FileService();
        }
        return instance;
    }

    /**
     * 保存上传的文件
     * @param filePart 文件 Part
     * @return 保存后的文件名
     */
    public String saveFile(Part filePart) throws IOException {
        // 验证文件
        validateFile(filePart);
        
        // 获取原始文件名
        String originalFilename = getFileName(filePart);
        String extension = getFileExtension(originalFilename);
        
        // 生成唯一文件名
        String newFilename = UUID.randomUUID().toString() + extension;
        
        // 保存文件
        Path targetPath = uploadPath.resolve(newFilename);
        try (InputStream inputStream = filePart.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
        
        logger.info("文件上传成功: {} -> {}", originalFilename, newFilename);
        return newFilename;
    }

    /**
     * 获取文件
     * @param filename 文件名
     * @return 文件对象
     */
    public File getFile(String filename) {
        if (filename == null || filename.isEmpty()) {
            throw new ValidationException("文件名不能为空");
        }
        
        // 防止路径遍历攻击
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new ValidationException("无效的文件名");
        }
        
        File file = uploadPath.resolve(filename).toFile();
        if (!file.exists()) {
            throw new NotFoundException("文件不存在: " + filename);
        }
        
        return file;
    }

    /**
     * 删除文件
     * @param filename 文件名
     * @return 是否删除成功
     */
    public boolean deleteFile(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        
        try {
            Path filePath = uploadPath.resolve(filename);
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("文件删除成功: {}", filename);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("删除文件失败: {}", filename, e);
            return false;
        }
    }

    /**
     * 验证文件
     */
    private void validateFile(Part filePart) {
        if (filePart == null || filePart.getSize() == 0) {
            throw new ValidationException("请选择要上传的文件");
        }
        
        // 验证文件大小
        if (filePart.getSize() > MAX_FILE_SIZE) {
            throw new ValidationException("文件大小超过限制（最大5MB）");
        }
        
        // 验证文件类型
        String contentType = filePart.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new ValidationException("不支持的文件类型，仅支持 jpg、png、gif");
        }
        
        // 验证文件扩展名
        String filename = getFileName(filePart);
        String extension = getFileExtension(filename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("不支持的文件类型，仅支持 jpg、png、gif");
        }
    }

    /**
     * 从 Part 获取文件名
     */
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        if (contentDisposition != null) {
            for (String token : contentDisposition.split(";")) {
                if (token.trim().startsWith("filename")) {
                    return token.substring(token.indexOf('=') + 1).trim()
                            .replace("\"", "");
                }
            }
        }
        return "unknown";
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            return filename.substring(lastDot);
        }
        return "";
    }

    /**
     * 根据文件名获取 Content-Type
     */
    public String getContentType(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        return switch (extension) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".gif" -> "image/gif";
            default -> "application/octet-stream";
        };
    }
}
