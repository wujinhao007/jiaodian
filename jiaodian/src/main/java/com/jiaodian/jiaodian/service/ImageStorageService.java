package com.jiaodian.jiaodian.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.BusinessException;

/** 保存新闻及产品图片；仅接收识别为 PNG、JPEG、GIF 或 WebP 的文件。 */
@Service
public class ImageStorageService {
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    private final Path uploadDirectory;

    public ImageStorageService(
            @Value("${jiaodian.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String storeNewsImage(MultipartFile image) {
        return store(image, "news");
    }

    public String storeCatalogImage(MultipartFile image) {
        return store(image, "catalog");
    }

    public Path getNewsImageDirectory() {
        return uploadDirectory.resolve("news").normalize();
    }

    public Path getCatalogImageDirectory() {
        return uploadDirectory.resolve("catalog").normalize();
    }

    private String store(MultipartFile image, String directoryName) {
        if (image == null || image.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的图片");
        }
        if (image.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(413, "图片不能超过 5 MB");
        }

        byte[] content;
        try {
            content = image.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("读取上传图片失败", e);
        }
        if (content.length == 0) {
            throw new BusinessException(400, "图片内容不能为空");
        }
        if (content.length > MAX_IMAGE_SIZE) {
            throw new BusinessException(413, "图片不能超过 5 MB");
        }

        String extension = detectImageExtension(content);
        if (extension == null) {
            throw new BusinessException(400, "仅支持 PNG、JPG、GIF 或 WebP 图片");
        }

        Path imageDirectory = uploadDirectory.resolve(directoryName).normalize();
        String filename = UUID.randomUUID() + extension;
        Path destination = imageDirectory.resolve(filename).normalize();
        if (!destination.startsWith(imageDirectory)) {
            throw new IllegalStateException("生成的图片路径无效");
        }

        try {
            Files.createDirectories(imageDirectory);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new IllegalStateException("保存图片失败", e);
        }

        return "/api/uploads/" + directoryName + "/" + filename;
    }

    private String detectImageExtension(byte[] content) {
        if (content.length >= 8
                && (content[0] & 0xff) == 0x89
                && content[1] == 0x50
                && content[2] == 0x4e
                && content[3] == 0x47
                && content[4] == 0x0d
                && content[5] == 0x0a
                && content[6] == 0x1a
                && content[7] == 0x0a) {
            return ".png";
        }
        if (content.length >= 3
                && (content[0] & 0xff) == 0xff
                && (content[1] & 0xff) == 0xd8
                && (content[2] & 0xff) == 0xff) {
            return ".jpg";
        }
        if (content.length >= 6
                && content[0] == 'G'
                && content[1] == 'I'
                && content[2] == 'F'
                && content[3] == '8'
                && (content[4] == '7' || content[4] == '9')
                && content[5] == 'a') {
            return ".gif";
        }
        if (content.length >= 12
                && content[0] == 'R'
                && content[1] == 'I'
                && content[2] == 'F'
                && content[3] == 'F'
                && content[8] == 'W'
                && content[9] == 'E'
                && content[10] == 'B'
                && content[11] == 'P') {
            return ".webp";
        }
        return null;
    }
}
