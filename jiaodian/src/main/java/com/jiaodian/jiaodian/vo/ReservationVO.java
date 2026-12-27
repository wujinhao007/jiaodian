package com.jiaodian.jiaodian.vo;

import java.util.Date;
import lombok.Data;

/**
 * 管理员待审核预定列表的展示视图，含通过关联查询获得的用户和农资名称。
 */
@Data
public class ReservationVO {
    /** 预定记录主键。 */
    private Long id;
    /** 提交预定用户的显示名称。 */
    private String userName;
    /** 被预定农资主键，供前端跳转农资详情。 */
    private Long productId;
    /** 被预定农资名称。 */
    private String productName;
    /** 农资图片地址。 */
    private String image;
    /** 预定数量。 */
    private Integer quantity;
    /** 当前审核状态。 */
    private String status;
    /** 预定创建时间。 */
    private Date createTime;
    /** 最近一次审核意见。 */
    private String reviewComment;
    /** 最近一次审核时间。 */
    private Date reviewTime;
}
