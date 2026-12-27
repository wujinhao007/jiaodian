package com.jiaodian.jiaodian.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.MemoRequest;
import com.jiaodian.jiaodian.entity.Memo;
import com.jiaodian.jiaodian.mapper.MemoMapper;

/** 备忘录业务层；所有操作仅作用于当前登录用户自己的备忘。 */
@Service
public class MemoService {
    @Autowired
    private MemoMapper memoMapper;

    /**
     * 查询当前用户的全部备忘，最近修改的排在前面。
     *
     * @param userId 当前登录用户 ID
     * @return 该用户的备忘列表
     */
    public List<Memo> listMine(Long userId) {
        QueryWrapper<Memo> query = new QueryWrapper<>();
        query.eq("user_id", userId);
        query.orderByDesc("update_time");
        query.orderByDesc("id");
        return memoMapper.selectList(query);
    }

    /**
     * 新增备忘；创建时间和修改时间都记为当前时间。
     *
     * @param userId 当前登录用户 ID
     * @param req 备忘内容
     * @return 已保存的备忘
     */
    @Transactional
    public Memo create(Long userId, MemoRequest req) {
        Date now = new Date();
        Memo memo = new Memo();
        memo.setUserId(userId);
        memo.setContent(req.getContent().trim());
        memo.setCreateTime(now);
        memo.setUpdateTime(now);
        memoMapper.insert(memo);
        return memo;
    }

    /**
     * 修改本人备忘的内容，并刷新修改时间。
     *
     * @param userId 当前登录用户 ID
     * @param id 备忘 ID
     * @param req 新的备忘内容
     * @return 修改后的备忘
     * @throws BusinessException 备忘不存在或不属于当前用户时抛出 404
     */
    @Transactional
    public Memo update(Long userId, Long id, MemoRequest req) {
        Memo memo = requireOwn(userId, id);
        memo.setContent(req.getContent().trim());
        memo.setUpdateTime(new Date());
        memoMapper.updateById(memo);
        return memo;
    }

    /**
     * 删除本人备忘。
     *
     * @param userId 当前登录用户 ID
     * @param id 备忘 ID
     * @return 删除的记录数
     * @throws BusinessException 备忘不存在或不属于当前用户时抛出 404
     */
    @Transactional
    public int delete(Long userId, Long id) {
        requireOwn(userId, id);
        return memoMapper.deleteById(id);
    }

    private Memo requireOwn(Long userId, Long id) {
        Memo memo = memoMapper.selectById(id);
        if (memo == null || !userId.equals(memo.getUserId())) {
            throw new BusinessException(404, "备忘不存在");
        }
        return memo;
    }
}
