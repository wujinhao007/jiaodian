package com.jiaodian.jiaodian.vo;

import java.util.Date;

import lombok.Data;

/** 已完成审核的农资预定或农具租借记录。 */
@Data
public class FarmerTransactionVO {
    private Long id;
    private String recordType;
    private Long farmerId;
    private String farmerName;
    private String farmerPhone;
    private String farmerAddress;
    private String itemName;
    private String unit;
    private Integer quantity;
    private String status;
    private Date applicationTime;
    private Date reviewTime;
    private Date transactionTime;
    private String reviewComment;
    private Boolean completed;
    private Date startTime;
    private Date endTime;
}
