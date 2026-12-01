package club.itstudio.manager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 头像与门禁底片文件的格式校验、落盘和清理工具。
 */
public final class AvatarStorageHelper {

    public static final long MAX_AVATAR_BYTES = 5L * 1024 * 1024;
    private static final String AVATAR_URL_PREFIX = "/api/uploads/avatars/";
    private static final Logger logger = LoggerFactory.getLogger(AvatarStorageHelper.class);

    public record StoredAvatar(Path filePath, String avatarUrl) {
    }

    private AvatarStorageHelper() {
    }

    /**
     * 校验魔数并返回受支持的图片扩展名。
     */
    public static String detectImageExtension(byte[] header, int length) {
        if (header == null || length <= 0) {
            throw new IllegalArgumentException("只允许上传 JPG、PNG、GIF 或 WebP 图片");
        }
        int safeLen = Math.min(header.length, length);
        if (safeLen >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 0x50
                && header[2] == 0x4E
                && header[3] == 0x47
                && header[4] == 0x0D
                && header[5] == 0x0A
                && header[6] == 0x1A
                && header[7] == 0x0A) {
            return ".png";
        }
        if (safeLen >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (safeLen >= 6
                && header[0] == 'G'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == '8'
                && (header[4] == '7' || header[4] == '9')
                && header[5] == 'a') {
            return ".gif";
        }
        if (safeLen >= 12
                && header[0] == 'R'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == 'F'
                && header[8] == 'W'
                && header[9] == 'E'
                && header[10] == 'B'
                && header[11] == 'P') {
            return ".webp";
        }
        throw new IllegalArgumentException("只允许上传 JPG、PNG、GIF 或 WebP 图片");
    }

    public static Path resolveUploadRoot(String uploadBasePath) {
        if (uploadBasePath == null || uploadBasePath.isBlank()) {
            throw new IllegalArgumentException("未配置上传目录");
        }
        return Paths.get(uploadBasePath).toAbsolutePath().normalize();
    }

    /**
     * 校验字节流为合法图片且不超过 5MB 后写入头像目录（不触发 chmod，兼容 NFSv4 ACL）。
     */
    public static StoredAvatar storeAvatarBytes(String uploadBasePath, byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("上传文件为空");
        }
        if (bytes.length > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("图片大小不能超过 5MB");
        }
        String ext = detectImageExtension(bytes, bytes.length);
        Path uploadRoot = resolveUploadRoot(uploadBasePath);
        Path uploadDir = uploadRoot.resolve("avatars").normalize();
        if (!uploadDir.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("非法的上传目录");
        }
        Files.createDirectories(uploadDir);

        String filename = UUID.randomUUID() + ext;
        Path filePath = uploadDir.resolve(filename).normalize();
        if (!filePath.startsWith(uploadDir)) {
            throw new IllegalArgumentException("非法的上传路径");
        }
        Files.write(filePath, bytes);
        return new StoredAvatar(filePath, AVATAR_URL_PREFIX + filename);
    }

    public static void deletePreviousLocalAvatar(String previousAvatarUrl, Path uploadRoot) {
        if (previousAvatarUrl == null || !previousAvatarUrl.startsWith(AVATAR_URL_PREFIX) || uploadRoot == null) {
            return;
        }
        String previousFilename = previousAvatarUrl.substring(AVATAR_URL_PREFIX.length());
        Path avatarRoot = uploadRoot.resolve("avatars").normalize();
        Path previousFile = avatarRoot.resolve(previousFilename).normalize();
        if (!previousFile.startsWith(avatarRoot)) {
            logger.warn("拒绝删除越界的旧头像路径: {}", previousAvatarUrl);
            return;
        }
        try {
            Files.deleteIfExists(previousFile);
        } catch (IOException e) {
            logger.warn("旧头像文件删除失败，不影响本次上传: {}", previousFile, e);
        }
    }

    public static void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("清理临时头像文件失败: {}", path, e);
        }
    }
}
