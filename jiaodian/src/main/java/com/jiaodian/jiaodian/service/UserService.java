package com.jiaodian.jiaodian.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.LoginRequest;
import com.jiaodian.jiaodian.dto.ProfileRequest;
import com.jiaodian.jiaodian.dto.RegisterRequest;
import com.jiaodian.jiaodian.entity.ProducePurchase;
import com.jiaodian.jiaodian.entity.ReliefFund;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProducePurchaseMapper;
import com.jiaodian.jiaodian.mapper.ReliefFundMapper;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.util.JwtUtil;
import com.jiaodian.jiaodian.vo.LoginResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** 用户业务层；集中处理用户查询、资料维护、注册密码处理和登录认证。 */
@Service
public class UserService {
    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private RentalMapper rentalMapper;
    @Autowired
    private ProducePurchaseMapper producePurchaseMapper;
    @Autowired
    private ReliefFundMapper reliefFundMapper;
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 管理员查询全部用户。
     *
     * @param userId 发起查询的登录用户 ID
     * @return 所有用户记录
     * @throws BusinessException 操作者不是管理员时抛出 403
     */
    public List<User> list(Long userId) {
        requireAdmin(userId);
        return userMapper.selectList(null);
    }

    /**
     * 管理员按数据库主键读取用户，不存在时转换为 404 业务异常。
     *
     * @param userId 发起查询的登录用户 ID
     * @param id 用户主键
     * @return 查询到的用户
     * @throws BusinessException 操作者不是管理员或找不到用户时抛出异常
     */
    public User getById(Long userId, Long id) {
        requireAdmin(userId);
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    /**
     * 管理员按主键删除用户记录；有预定或租借记录的用户拒绝删除，避免外键约束报错。
     *
     * @param userId 发起删除的登录用户 ID
     * @param id 要删除的用户主键
     * @return 数据库实际删除的行数
     * @throws BusinessException 操作者不是管理员、用户不存在或仍有业务记录时抛出
     */
    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在");
        }

        QueryWrapper<Reservation> reservationQuery = new QueryWrapper<>();
        reservationQuery.eq("user_id", id);
        if (reservationMapper.selectCount(reservationQuery) > 0) {
            throw new BusinessException(409, "该用户已有农资预定记录，无法删除");
        }

        QueryWrapper<Rental> rentalQuery = new QueryWrapper<>();
        rentalQuery.eq("user_id", id);
        if (rentalMapper.selectCount(rentalQuery) > 0) {
            throw new BusinessException(409, "该用户已有农具租借记录，无法删除");
        }

        QueryWrapper<ProducePurchase> purchaseQuery = new QueryWrapper<>();
        purchaseQuery.eq("user_id", id);
        if (producePurchaseMapper.selectCount(purchaseQuery) > 0) {
            throw new BusinessException(409, "该用户已有农产品收购记录，无法删除");
        }

        QueryWrapper<ReliefFund> reliefQuery = new QueryWrapper<>();
        reliefQuery.eq("user_id", id);
        if (reliefFundMapper.selectCount(reliefQuery) > 0) {
            throw new BusinessException(409, "该用户已有救助金发放记录，无法删除");
        }

        return userMapper.deleteById(id);
    }

    /**
     * 管理员更新用户资料；只允许修改姓名、电话和地址，身份字段保留数据库原值。
     *
     * @param userId 发起更新的登录用户 ID
     * @param id 要更新的用户主键
     * @param req 请求体提供的用户资料
     * @return 更新后的用户对象
     * @throws BusinessException 操作者不是管理员或目标用户不存在时抛出异常
     */
    public User update(Long userId, Long id, ProfileRequest req) {
        requireAdmin(userId);
        User dbUser = userMapper.selectById(id);
        if (dbUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (req.getName() != null) {
            dbUser.setName(req.getName());
        }
        if (req.getPhone() != null) {
            dbUser.setPhone(req.getPhone());
        }
        if (req.getAddress() != null) {
            dbUser.setAddress(req.getAddress());
        }
        userMapper.updateById(dbUser);
        return dbUser;
    }

    /**
     * 更新当前用户的个人资料；仅允许修改姓名、电话和地址。
     *
     * @param userId 当前登录用户 ID
     * @param req 待更新的个人资料
     * @return 更新后的用户记录
     * @throws BusinessException 用户不存在时抛出 404
     */
    public User updateProfile(Long userId, ProfileRequest req) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        user.setName(req.getName());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        userMapper.updateById(user);
        return user;
    }

    /**
     * 注册新用户；拒绝重复用户名、哈希明文密码、补默认 FARMER 角色并插入数据库。
     *
     * @param request 注册用户名和明文密码
     * @return 保存后的用户对象（密码字段已替换为哈希值）
     * @throws BusinessException 用户名已存在时抛出 400
     */
    public User register(RegisterRequest request) {
        String username = request.getUsername().trim();

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }

        String rawPassword = request.getPassword();
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(400, "密码不能超过 72 个 UTF-8 字节");
        }
        String hashedPassword = PASSWORD_ENCODER.encode(rawPassword);

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashedPassword);
        user.setRole("FARMER");
        user.setCreateTime(new Date());
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(409, "用户名已存在");
        }

        return user;
    }

    /**
     * 校验登录凭据；按用户名查询用户、用 BCrypt 比对密码，成功后签发 JWT。
     *
     * @param request 请求体中提供的用户名和明文密码
     * @return 包含 JWT 和数据库用户信息的登录结果
     * @throws BusinessException 用户不存在或密码错误时抛出 401
     */
    public LoginResult login(LoginRequest request) {
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername().trim());
        User dbUser = userMapper.selectOne(wrapper);
        if (dbUser == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 验证登录密码
        boolean ok = PASSWORD_ENCODER.matches(request.getPassword(), dbUser.getPassword());
        if (!ok) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 生成登录令牌
        String token = jwtUtil.createToken(dbUser.getId());
        LoginResult lr = new LoginResult();
        lr.setToken(token);
        lr.setUser(dbUser);
        return lr;
    }

    /**
     * 检查调用者是否为管理员，供用户管理接口复用。
     *
     * @param userId 待检查的登录用户 ID
     * @throws BusinessException 用户不存在或角色不是 ADMIN 时抛出 403
     */
    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }

}
