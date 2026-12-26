package com.jiaodian.jiaodian.vo;

import java.util.List;

import com.jiaodian.jiaodian.entity.User;
import lombok.Data;

/** 管理员查看的农户资料及其已完成审核业务记录。 */
@Data
public class FarmerActivityVO {
    private User farmer;
    private List<FarmerTransactionVO> transactions;
}
