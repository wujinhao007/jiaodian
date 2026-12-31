package com.jiaodian.jiaodian.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 映射 gallery_photos 表中的合作社图集照片。 */
@Data
@TableName("gallery_photos")
public class GalleryPhoto {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String image;
    private String description;
    /** 图集照片附带的视频地址，可为空。 */
    private String video;
}
