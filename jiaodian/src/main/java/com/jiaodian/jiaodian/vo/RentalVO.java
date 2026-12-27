package com.jiaodian.jiaodian.vo;

import java.util.Date;

import lombok.Data;

/**
 * 租借列表的展示视图，包含从用户和农具表关联得到的名称。
 */
@Data
public class RentalVO {
    /** 租借单主键。 */
    private Long id;
    /** 申请用户的显示名称。 */
    private String userName;
    /** 被租借农具主键，供前端跳转农具详情。 */
    private Long toolId;
    /** 被租借农具名称。 */
    private String toolName;
    /** 农具图片地址。 */
    private String image;
    /** 申请租借数量。 */
    private Integer quantity;
    /** 租借开始时间。 */
    private Date startTime;
    /** 计划归还时间。 */
    private Date endTime;
    /** 租借申请创建时间。 */
    private Date createTime;
    /** 当前审核状态。 */
    private String status;
    /** 最近一次审核意见。 */
    private String reviewComment;
    /** 最近一次审核时间。 */
    private Date reviewTime;
}
