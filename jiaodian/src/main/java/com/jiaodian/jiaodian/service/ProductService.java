package com.jiaodian.jiaodian.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProductRequest;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProductMapper;
import com.jiaodian.jiaodian.mapper.PriceRecordMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 农资模块业务层；提供公开读取和管理员上架能力。 */
@Service
public class ProductService {
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private PriceRecordMapper priceRecordMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ImageStorageService imageStorageService;

    public String uploadImage(Long userId, MultipartFile image) {
        requireAdmin(userId);
        return imageStorageService.storeCatalogImage(image);
    }

    /**
     * 查询农资目录；供所有已登录用户浏览，不在读取路径执行管理员检查。
     *
     * @return products 表中的全部农资
     */
    public List<Product> list() {
        return productMapper.selectList(null);
    }

    /**
     * 按主键查询农资，不存在时返回 404 业务异常。
     *
     * @param id 农资主键
     * @return 查询到的农资记录
     * @throws BusinessException 找不到农资时抛出 404
     */
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "农资不存在");
        }
        return product;
    }

    /**
     * 管理员上架农资；验证角色后将 DTO 字段复制到实体并插入数据库。
     *
     * @param userId 发起上架操作的登录用户 ID
     * @param req 农资名称、分类、单位、价格、库存、描述和图片地址
     * @return 新建并保存的农资记录
     * @throws BusinessException 操作者不是管理员时抛出 403
     */
    public Product create(Long userId, ProductRequest req) {
        requireAdmin(userId);

        Product product = new Product();
        product.setName(req.getName());
        product.setCategory(req.getCategory());
        product.setUnit(req.getUnit());
        product.setPrice(req.getPrice());
        product.setStock(req.getStock());
        product.setDescription(req.getDescription());
        product.setImage(req.getImage());
        productMapper.insert(product);
        return product;
    }

    /**
     * 管理员更新已上架农资的可编辑字段。
     *
     * @param userId 发起更新的登录用户 ID
     * @param id 农资主键
     * @param req 新的农资信息
     * @return 更新后的农资记录
     * @throws BusinessException 非管理员或农资不存在时抛出异常
     */
    public Product update(Long userId, Long id, ProductRequest req) {
        requireAdmin(userId);
        getById(id);
        productMapper.updateDetails(
                id,
                req.getName(),
                req.getCategory(),
                req.getUnit(),
                req.getPrice(),
                req.getDescription(),
                req.getImage());
        return getById(id);
    }

    /**
     * 管理员删除农资；有预定或价格历史记录时拒绝删除以保留关联数据。
     *
     * @param userId 发起删除的登录用户 ID
     * @param id 农资主键
     * @return 数据库实际删除的行数
     * @throws BusinessException 非管理员、农资不存在或存在关联记录时抛出异常
     */
    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        getById(id);

        QueryWrapper<Reservation> reservationQuery = new QueryWrapper<>();
        reservationQuery.eq("product_id", id);
        if (reservationMapper.selectCount(reservationQuery) > 0
                || priceRecordMapper.countByProductId(id) > 0) {
            throw new BusinessException(409, "该农资已有预定或价格记录，无法删除");
        }
        return productMapper.deleteById(id);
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
            throw new BusinessException(403, "无权管理农资");
        }
    }
}
