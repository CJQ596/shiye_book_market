package com.nchu.bookmarket.service;

import com.nchu.bookmarket.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 封面文件存储：负责 WAR 之外的目录初始化、项目自带占位图复制、上传校验与 UUID 重命名。
 */
@Service
public class FileStorageService implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    public static final long MAX_COVER_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Pattern STORED_FILENAME =
            Pattern.compile("^[A-Za-z0-9_-]+\\.(jpg|jpeg|png|webp)$", Pattern.CASE_INSENSITIVE);

    private final ResourcePatternResolver resourceResolver = new PathMatchingResourcePatternResolver();

    @Value("${upload.dir}")
    private String configuredUploadDir;

    private Path uploadRoot;

    @Override
    public void afterPropertiesSet() {
        if (configuredUploadDir == null || configuredUploadDir.trim().isEmpty()) {
            throw new IllegalStateException("app.properties 中缺少 upload.dir 配置");
        }
        try {
            uploadRoot = Paths.get(configuredUploadDir.trim()).toAbsolutePath().normalize();
            Files.createDirectories(uploadRoot);
            copySeedCovers();
            log.info("上传目录已就绪: {}", uploadRoot);
        } catch (IOException ex) {
            throw new IllegalStateException("无法初始化上传目录: " + configuredUploadDir, ex);
        }
    }

    public Path getUploadDir() {
        if (uploadRoot == null) {
            throw new IllegalStateException("上传目录尚未初始化");
        }
        return uploadRoot;
    }

    public static boolean isStoredFilename(String filename) {
        return filename != null && STORED_FILENAME.matcher(filename).matches();
    }

    /**
     * 校验并保存封面：非空、5MB、扩展名、MIME、图片魔数全部通过后，用 UUID 重命名写入上传目录。
     *
     * @return 仅用于数据库 cover_path 的相对文件名（不含目录）
     */
    public String saveCover(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() <= 0) {
            throw new BusinessException("请选择封面图片");
        }
        if (file.getSize() > MAX_COVER_BYTES) {
            throw new BusinessException("封面图片大小不能超过 5MB");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 JPG、JPEG、PNG、WEBP 格式的封面图片");
        }
        String expectedMime = switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "";
        };
        String submittedMime = normalizeMime(file.getContentType());
        if (!expectedMime.equals(submittedMime)) {
            throw new BusinessException("文件类型与扩展名不一致，仅支持 JPG、JPEG、PNG、WEBP 图片");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BusinessException("封面图片读取失败，请重试");
        }
        if (bytes.length == 0) {
            throw new BusinessException("请选择封面图片");
        }
        if (bytes.length > MAX_COVER_BYTES) {
            throw new BusinessException("封面图片大小不能超过 5MB");
        }
        if (!magicMatches(extension, bytes)) {
            throw new BusinessException("文件内容不是有效的图片，请上传真实的 JPG、PNG 或 WEBP 图片");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = uploadRoot.resolve(filename).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new BusinessException("文件保存路径不合法");
        }
        try {
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException ex) {
            log.error("保存封面失败, target={}", target, ex);
            throw new BusinessException("封面图片保存失败，请稍后重试");
        }
        return filename;
    }

    /**
     * 事务失败或更新失败后的尽力清理，不影响原始异常。
     */
    public void deleteQuietly(String filename) {
        if (uploadRoot == null || !isStoredFilename(filename)) {
            return;
        }
        Path target = uploadRoot.resolve(filename).normalize();
        if (!target.startsWith(uploadRoot)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            log.warn("清理上传文件失败: {}", filename, ex);
        }
    }

    private void copySeedCovers() throws IOException {
        Resource[] resources = resourceResolver.getResources("classpath*:seed-covers/*.jpg");
        int copied = 0;
        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (!isStoredFilename(filename)) {
                continue;
            }
            Path target = uploadRoot.resolve(filename).normalize();
            if (!target.startsWith(uploadRoot) || Files.exists(target)) {
                continue;
            }
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, target);
                copied++;
            } catch (FileAlreadyExistsException ignored) {
                // 并发初始化/已存在同名占位图时忽略
            }
        }
        if (copied > 0) {
            log.info("已复制 {} 张初始占位封面到上传目录", copied);
        }
    }

    private static String extensionOf(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }
        String name = originalFilename.trim();
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String normalizeMime(String contentType) {
        if (contentType == null) {
            return "";
        }
        int semicolon = contentType.indexOf(';');
        String value = semicolon >= 0 ? contentType.substring(0, semicolon) : contentType;
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean magicMatches(String extension, byte[] bytes) {
        if ("jpg".equals(extension) || "jpeg".equals(extension)) {
            return bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
        }
        if ("png".equals(extension)) {
            byte[] signature = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
            if (bytes.length < signature.length) {
                return false;
            }
            for (int i = 0; i < signature.length; i++) {
                if (bytes[i] != signature[i]) {
                    return false;
                }
            }
            return true;
        }
        if ("webp".equals(extension)) {
            return bytes.length >= 12
                    && "RIFF".equals(new String(bytes, 0, 4, StandardCharsets.US_ASCII))
                    && "WEBP".equals(new String(bytes, 8, 4, StandardCharsets.US_ASCII));
        }
        return false;
    }
}
