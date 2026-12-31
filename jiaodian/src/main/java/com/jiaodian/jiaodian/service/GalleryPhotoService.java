package com.jiaodian.jiaodian.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.GalleryPhotoRequest;
import com.jiaodian.jiaodian.entity.GalleryPhoto;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.GalleryPhotoMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 合作社图集管理；公开读取，写操作仅限管理员。 */
@Service
public class GalleryPhotoService {
    @Autowired
    private GalleryPhotoMapper galleryPhotoMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VideoStorageService videoStorageService;

    public List<GalleryPhoto> list() {
        QueryWrapper<GalleryPhoto> query = new QueryWrapper<>();
        query.orderByDesc("id");
        return galleryPhotoMapper.selectList(query);
    }

    public GalleryPhoto create(Long userId, GalleryPhotoRequest request) {
        requireAdmin(userId);
        GalleryPhoto photo = new GalleryPhoto();
        applyRequest(photo, request);
        galleryPhotoMapper.insert(photo);
        return photo;
    }

    public GalleryPhoto update(Long userId, Long id, GalleryPhotoRequest request) {
        requireAdmin(userId);
        GalleryPhoto photo = getById(id);
        applyRequest(photo, request);
        galleryPhotoMapper.updateById(photo);
        return photo;
    }

    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        getById(id);
        int deleted = galleryPhotoMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException(404, "图集照片不存在");
        }
        return deleted;
    }

    private GalleryPhoto getById(Long id) {
        GalleryPhoto photo = galleryPhotoMapper.selectById(id);
        if (photo == null) {
            throw new BusinessException(404, "图集照片不存在");
        }
        return photo;
    }

    private void applyRequest(GalleryPhoto photo, GalleryPhotoRequest request) {
        photo.setTitle(request.getTitle().trim());
        photo.setImage(request.getImage().trim());
        photo.setDescription(request.getDescription() == null
                ? "" : request.getDescription().trim());
        String video = request.getVideo();
        photo.setVideo(video == null || video.trim().isEmpty() ? null : video.trim());
    }

    /**
     * 上传图集视频，供管理员为图集照片附加视频。
     *
     * @param userId 当前登录管理员 ID
     * @param video 上传的视频文件
     * @return 视频的站内访问地址
     */
    public String uploadVideo(Long userId, MultipartFile video) {
        requireAdmin(userId);
        return videoStorageService.storeVideo(video);
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权管理精美图集");
        }
    }
}
