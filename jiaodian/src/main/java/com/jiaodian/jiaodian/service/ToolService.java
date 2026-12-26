package com.jiaodian.jiaodian.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ToolRequest;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ToolMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 农具目录业务层；提供公开读取和管理员上架能力。 */
@Service
public class ToolService {
    @Autowired
    private ToolMapper toolMapper;
    @Autowired
    private RentalMapper rentalMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 获取全部农具供农具目录使用；读取操作不额外检查管理员角色。
     *
     * @return tools 表中的全部农具
     */
    public List<Tool> list() {
        return toolMapper.selectList(null);
    }

    public Tool getById(Long id) {
        Tool tool = toolMapper.selectById(id);
        if (tool == null) {
            throw new BusinessException(404, "农具不存在");
        }
        return tool;
    }

    /**
     * 管理员上架农具；验证角色后将 DTO 字段复制到实体并插入数据库。
     *
     * @param userId 发起上架操作的登录用户 ID
     * @param req 农具名称、单位、价格、库存、描述和图片地址
     * @return 新建并保存的农具记录
     * @throws BusinessException 操作者不是管理员时抛出 403
     */
    public Tool create(Long userId, ToolRequest req) {
        requireAdmin(userId);

        Tool tool = new Tool();
        tool.setName(req.getName());
        tool.setUnit(req.getUnit());
        tool.setPrice(req.getPrice());
        tool.setStock(req.getStock());
        tool.setDescription(req.getDescription());
        tool.setImage(req.getImage());
        toolMapper.insert(tool);
        return tool;
    }

    /**
     * 管理员更新已上架农具的可编辑字段。
     *
     * @param userId 发起更新的登录用户 ID
     * @param id 农具主键
     * @param req 新的农具信息
     * @return 更新后的农具记录
     * @throws BusinessException 非管理员或农具不存在时抛出异常
     */
    public Tool update(Long userId, Long id, ToolRequest req) {
        requireAdmin(userId);
        Tool tool = toolMapper.selectById(id);
        if (tool == null) {
            throw new BusinessException(404, "农具不存在");
        }

        tool.setName(req.getName());
        tool.setUnit(req.getUnit());
        tool.setPrice(req.getPrice());
        tool.setStock(req.getStock());
        tool.setDescription(req.getDescription());
        tool.setImage(req.getImage());
        toolMapper.updateById(tool);
        return tool;
    }

    /**
     * 管理员删除农具；有租借记录时拒绝删除以保留关联数据。
     *
     * @param userId 发起删除的登录用户 ID
     * @param id 农具主键
     * @return 数据库实际删除的行数
     * @throws BusinessException 非管理员、农具不存在或存在租借记录时抛出异常
     */
    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        Tool tool = toolMapper.selectById(id);
        if (tool == null) {
            throw new BusinessException(404, "农具不存在");
        }

        QueryWrapper<Rental> rentalQuery = new QueryWrapper<>();
        rentalQuery.eq("tool_id", id);
        if (rentalMapper.selectCount(rentalQuery) > 0) {
            throw new BusinessException(409, "该农具已有租借记录，无法删除");
        }
        return toolMapper.deleteById(id);
    }

    /**
     * 验证当前用户的管理员角色；权限判断使用数据库中的用户记录。
     *
     * @param userId 待验证的用户 ID
     * @throws BusinessException 用户不存在或不是 ADMIN 时拒绝操作
     */
    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权管理农具");
        }
    }
}
