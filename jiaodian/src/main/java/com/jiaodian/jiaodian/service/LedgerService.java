package com.jiaodian.jiaodian.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.PurchaseRecordRequest;
import com.jiaodian.jiaodian.entity.PurchaseRecord;
import com.jiaodian.jiaodian.mapper.LedgerMapper;
import com.jiaodian.jiaodian.mapper.PurchaseRecordMapper;
import com.jiaodian.jiaodian.vo.LedgerEntryVO;
import com.jiaodian.jiaodian.vo.LedgerVO;

/** 记账本业务层；汇总预定、租借支出与收购收入，并维护收购收入记录。 */
@Service
public class LedgerService {
    @Autowired
    private LedgerMapper ledgerMapper;
    @Autowired
    private PurchaseRecordMapper purchaseRecordMapper;

    /**
     * 组装当前用户的记账本：合并三类账单、按时间倒序排列并统计合计金额。
     *
     * @param userId 当前登录用户 ID
     * @return 账单明细及收入、支出合计
     */
    public LedgerVO getLedger(Long userId) {
        List<LedgerEntryVO> entries = new ArrayList<>();
        entries.addAll(ledgerMapper.selectReservationExpenses(userId));
        entries.addAll(ledgerMapper.selectRentalExpenses(userId));
        entries.addAll(ledgerMapper.selectPurchaseIncomes(userId));
        entries.sort(Comparator.comparing(LedgerEntryVO::getTime, Comparator.<Date>reverseOrder()));

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (LedgerEntryVO entry : entries) {
            BigDecimal amount = entry.getAmount() == null ? BigDecimal.ZERO : entry.getAmount();
            if ("PURCHASE".equals(entry.getSource())) {
                totalIncome = totalIncome.add(amount);
            } else if ("APPROVED".equals(entry.getStatus())) {
                // 只有审核通过的预定和租借才算实际支出，待审核与已拒绝不计入合计。
                totalExpense = totalExpense.add(amount);
            }
        }

        LedgerVO ledger = new LedgerVO();
        ledger.setEntries(entries);
        ledger.setTotalIncome(totalIncome);
        ledger.setTotalExpense(totalExpense);
        return ledger;
    }

    /**
     * 新增一条收购收入记录，记录所属用户取自 JWT。
     *
     * @param userId 当前登录用户 ID
     * @param req 农作物、数量、金额、收购时间与备注
     * @return 已保存的收入记录
     */
    @Transactional
    public PurchaseRecord createIncome(Long userId, PurchaseRecordRequest req) {
        PurchaseRecord record = new PurchaseRecord();
        record.setUserId(userId);
        record.setCropName(req.getCropName().trim());
        record.setQuantity(req.getQuantity());
        record.setUnit(req.getUnit() == null || req.getUnit().isBlank() ? "千克" : req.getUnit().trim());
        record.setAmount(req.getAmount());
        record.setPurchaseTime(req.getPurchaseTime());
        String remark = req.getRemark() == null || req.getRemark().isBlank() ? null : req.getRemark().trim();
        record.setRemark(remark);
        record.setCreateTime(new Date());
        purchaseRecordMapper.insert(record);
        return record;
    }

    /**
     * 删除本人录入的收购收入记录，避免误删他人数据。
     *
     * @param userId 当前登录用户 ID
     * @param id 收入记录 ID
     * @return 删除的记录数
     * @throws BusinessException 记录不存在或不属于当前用户时抛出 404
     */
    @Transactional
    public int deleteIncome(Long userId, Long id) {
        QueryWrapper<PurchaseRecord> query = new QueryWrapper<>();
        query.eq("id", id);
        query.eq("user_id", userId);
        int deleted = purchaseRecordMapper.delete(query);
        if (deleted == 0) {
            throw new BusinessException(404, "收入记录不存在");
        }
        return deleted;
    }
}
