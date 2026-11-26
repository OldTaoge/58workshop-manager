package club.itstudio.manager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class AvatarSyncService {

    private static final Logger logger = LoggerFactory.getLogger(AvatarSyncService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${app.upload.path}")
    private String uploadBasePath;

    /**
     * 从远程URL下载头像并保存到本地
     * @param avatarUrl 远程头像URL
     * @return 本地头像URL，如果失败返回null
     */
    public String syncAvatar(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            return null;
        }

        try {
            logger.info("开始同步头像: {}", avatarUrl);

            // 1. 下载头像
            byte[] imageBytes = downloadImage(avatarUrl);
            if (imageBytes == null) {
                logger.warn("下载头像失败: {}", avatarUrl);
                return null;
            }

            // 2. 保存到本地
            String localPath = saveImage(imageBytes, avatarUrl);
            logger.info("头像同步成功: {} -> {}", avatarUrl, localPath);

            return localPath;
        } catch (Exception e) {
            logger.error("同步头像失败: {}", avatarUrl, e);
            return null;
        }
    }

    /**
     * 从远程URL下载图片
     */
    private byte[] downloadImage(String imageUrl) {
        try {
            return restTemplate.getForObject(imageUrl, byte[].class);
        } catch (Exception e) {
            logger.error("下载图片失败: {}", imageUrl, e);
            return null;
        }
    }

    /**
     * 保存图片到本地，保留原始格式
     */
    private String saveImage(byte[] imageBytes, String originalUrl) throws IOException {
        // 创建上传目录
        Path uploadDir = Paths.get(uploadBasePath, "avatars");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // 从原始URL中提取文件扩展名，如果无法提取则默认使用jpg
        String extension = "jpg";
        if (originalUrl != null) {
            String urlLower = originalUrl.toLowerCase();
            if (urlLower.contains(".png")) {
                extension = "png";
            } else if (urlLower.contains(".gif")) {
                extension = "gif";
            } else if (urlLower.contains(".jpeg") || urlLower.contains(".jpg")) {
                extension = "jpg";
            } else if (urlLower.contains(".webp")) {
                extension = "webp";
            }
        }

        // 生成唯一文件名
        String filename = UUID.randomUUID() + "." + extension;
        Path filePath = uploadDir.resolve(filename);

        // 保存文件
        Files.write(filePath, imageBytes);

        // 返回相对路径 - 注意需要包含 /api 前缀，因为后端的 context-path 是 /api
        return "/api/uploads/avatars/" + filename;
    }
}
