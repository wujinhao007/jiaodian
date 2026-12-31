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

/** 保存新闻、图集使用的视频文件；仅接收识别为 MP4 或 WebM 的文件。 */
@Service
public class VideoStorageService {
    private static final long MAX_VIDEO_SIZE = 50L * 1024 * 1024;

    private final Path uploadDirectory;

    public VideoStorageService(
            @Value("${jiaodian.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public Path getVideoDirectory() {
        return uploadDirectory.resolve("videos").normalize();
    }

    /**
     * 校验并保存上传的视频，返回前端可直接访问的站内地址。
     *
     * @param video 上传的视频文件
     * @return 形如 /api/uploads/videos/xxx.mp4 的访问地址
     */
    public String storeVideo(MultipartFile video) {
        if (video == null || video.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的视频");
        }
        if (video.getSize() > MAX_VIDEO_SIZE) {
            throw new BusinessException(413, "视频不能超过 50 MB");
        }

        byte[] content;
        try {
            content = video.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("读取上传视频失败", e);
        }
        if (content.length == 0) {
            throw new BusinessException(400, "视频内容不能为空");
        }
        if (content.length > MAX_VIDEO_SIZE) {
            throw new BusinessException(413, "视频不能超过 50 MB");
        }

        String extension = detectVideoExtension(content);
        if (extension == null) {
            throw new BusinessException(400, "仅支持 MP4 或 WebM 视频");
        }

        Path videoDirectory = getVideoDirectory();
        String filename = UUID.randomUUID() + extension;
        Path destination = videoDirectory.resolve(filename).normalize();
        if (!destination.startsWith(videoDirectory)) {
            throw new IllegalStateException("生成的视频路径无效");
        }

        try {
            Files.createDirectories(videoDirectory);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new IllegalStateException("保存视频失败", e);
        }

        return "/api/uploads/videos/" + filename;
    }

    private String detectVideoExtension(byte[] content) {
        if (content.length >= 12
                && content[4] == 'f'
                && content[5] == 't'
                && content[6] == 'y'
                && content[7] == 'p') {
            return ".mp4";
        }
        if (content.length >= 4
                && (content[0] & 0xff) == 0x1a
                && (content[1] & 0xff) == 0x45
                && (content[2] & 0xff) == 0xdf
                && (content[3] & 0xff) == 0xa3) {
            return ".webm";
        }
        return null;
    }
}
