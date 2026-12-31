package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.GalleryPhotoRequest;
import com.jiaodian.jiaodian.entity.GalleryPhoto;
import com.jiaodian.jiaodian.service.GalleryPhotoService;

/** 合作社精美图集 API。 */
@RestController
public class GalleryPhotoController {
    @Autowired
    private GalleryPhotoService galleryPhotoService;

    @GetMapping("/gallery-photos")
    public Result<List<GalleryPhoto>> list() {
        return Result.success(galleryPhotoService.list());
    }

    @PostMapping("/gallery-photos")
    public Result<GalleryPhoto> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody GalleryPhotoRequest request) {
        return Result.success(galleryPhotoService.create(userId, request));
    }

    @PostMapping(value = "/gallery-photos/videos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadVideo(
            @RequestAttribute("userId") Long userId,
            @RequestPart("file") MultipartFile file) {
        return Result.success(galleryPhotoService.uploadVideo(userId, file));
    }

    @PutMapping("/gallery-photos/{id}")
    public Result<GalleryPhoto> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody GalleryPhotoRequest request) {
        return Result.success(galleryPhotoService.update(userId, id, request));
    }

    @DeleteMapping("/gallery-photos/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(galleryPhotoService.delete(userId, id));
    }
}
