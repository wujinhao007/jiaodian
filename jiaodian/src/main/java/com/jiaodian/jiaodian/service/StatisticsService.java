package com.jiaodian.jiaodian.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.StatisticsMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.util.DateRangeUtil;
import com.jiaodian.jiaodian.vo.BusinessProgressVO;
import com.jiaodian.jiaodian.vo.CategoryDistributionVO;
import com.jiaodian.jiaodian.vo.DashboardVO;
import com.jiaodian.jiaodian.vo.FarmerProfitVO;
import com.jiaodian.jiaodian.vo.MonthValueVO;
import com.jiaodian.jiaodian.vo.MonthlyTrendVO;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ProductRankVO;
import com.jiaodian.jiaodian.vo.ProfitDetailVO;
import com.jiaodian.jiaodian.vo.ProfitItemVO;
import com.jiaodian.jiaodian.vo.RevenueOverviewVO;
import com.jiaodian.jiaodian.vo.ReviewEfficiencyVO;
import com.jiaodian.jiaodian.vo.StockWarningVO;
import com.jiaodian.jiaodian.vo.ToolRankVO;

/**
 * 数据统计业务层，统一实现合作社与农户的统计口径：
 * 总收入 = 审核通过农资预定金额 + 审核通过农具租借金额；
 * 总支出 = 农产品收购金额 + 救助金发放金额；
 * 净利润 = 总收入 - 总支出。
 */
@Service
public class StatisticsService {
    /** 排行榜默认取前 10 名。 */
    private static final int DEFAULT_TOP_LIMIT = 10;
    /** 排行榜最多返回 100 名，避免一次查询过多数据。 */
    private static final int MAX_TOP_LIMIT = 100;
    /** 困难农户默认净收益阈值，单位元。 */
    private static final BigDecimal DEFAULT_POOR_THRESHOLD = new BigDecimal("500");

    @Autowired
    private StatisticsMapper statisticsMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 管理员首页核心指标概览。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点，留空按本年度
     * @param endTime 统计终点，留空按当前时间
     * @return 概览指标
     */
    public DashboardVO getDashboard(Long userId, String startTime, String endTime) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);

        long approvedReservations = statisticsMapper.countReservationsByStatus("APPROVED",
                range.start, range.end);
        long rejectedReservations = statisticsMapper.countReservationsByStatus("REJECTED",
                range.start, range.end);
        long approvedRentals = statisticsMapper.countRentalsByStatus("APPROVED", range.start, range.end);
        long rejectedRentals = statisticsMapper.countRentalsByStatus("REJECTED", range.start, range.end);

        DashboardVO vo = new DashboardVO();
        vo.setTotalFarmers(statisticsMapper.countFarmers());
        vo.setNewFarmers(statisticsMapper.countNewFarmers(range.start, range.end));
        vo.setPendingReservations(statisticsMapper.countPendingReservations());
        vo.setPendingRentals(statisticsMapper.countPendingRentals());
        vo.setStockWarningCount(statisticsMapper.selectStockWarnings().size());
        vo.setReservationCount(statisticsMapper.countReservations(range.start, range.end));
        vo.setRentalCount(statisticsMapper.countRentals(range.start, range.end));
        vo.setApprovalRate(percent(approvedReservations + approvedRentals,
                approvedReservations + rejectedReservations + approvedRentals + rejectedRentals));

        BigDecimal income = money(statisticsMapper.sumApprovedReservationAmount(range.start, range.end))
                .add(money(statisticsMapper.sumApprovedRentalAmount(range.start, range.end)));
        BigDecimal expense = money(statisticsMapper.sumPurchaseAmount(range.start, range.end))
                .add(money(statisticsMapper.sumReliefAmount(range.start, range.end)));
        vo.setTotalIncome(income);
        vo.setTotalExpense(expense);
        vo.setNetProfit(income.subtract(expense));
        return vo;
    }

    /**
     * 库存预警列表，按缺口从大到小排列。
     *
     * @param userId 当前登录管理员 ID
     * @param type 商品类型：all/product/tool
     * @param page 页码，从 1 开始
     * @param size 每页条数
     * @return 分页后的预警项
     */
    public PageResultVO<StockWarningVO> listStockWarnings(Long userId, String type, int page, int size) {
        requireAdmin(userId);
        List<StockWarningVO> all = statisticsMapper.selectStockWarnings();
        if ("product".equals(type) || "tool".equals(type)) {
            all.removeIf(item -> !type.equals(item.getItemType()));
        }
        return paginate(all, page, size);
    }

    /**
     * 业务完成进度统计。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param businessType 业务类型：reservation/rental/all
     * @return 完成进度
     */
    public BusinessProgressVO getBusinessProgress(Long userId, String startTime, String endTime,
            String businessType) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        boolean includeReservation = !"rental".equals(businessType);
        boolean includeRental = !"reservation".equals(businessType);

        long approved = 0;
        long completed = 0;
        if (includeReservation) {
            approved += statisticsMapper.countApprovedReservations(range.start, range.end);
            completed += statisticsMapper.countCompletedReservations(range.start, range.end);
        }
        if (includeRental) {
            approved += statisticsMapper.countApprovedRentals(range.start, range.end);
            completed += statisticsMapper.countCompletedRentals(range.start, range.end);
        }

        BusinessProgressVO vo = new BusinessProgressVO();
        vo.setTotalApproved(approved);
        vo.setCompleted(completed);
        vo.setUncompleted(approved - completed);
        vo.setCompletionRate(percent(completed, approved));
        return vo;
    }

    /**
     * 审核效率统计。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param businessType 业务类型：reservation/rental/all（时长由两类订单合并计算）
     * @return 平均审核时长与待审核等待时长
     */
    public ReviewEfficiencyVO getReviewEfficiency(Long userId, String startTime, String endTime,
            String businessType) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        ReviewEfficiencyVO vo = new ReviewEfficiencyVO();
        vo.setAvgReviewHours(hours(statisticsMapper.avgReviewHours(range.start, range.end)));
        vo.setAvgPendingHours(hours(statisticsMapper.avgPendingHours()));
        vo.setPendingReservations(statisticsMapper.countPendingReservations());
        vo.setPendingRentals(statisticsMapper.countPendingRentals());
        return vo;
    }

    /**
     * 农资销量与销售额排行榜。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param sortBy 排序字段：quantity 销量，amount 销售额
     * @param limit 返回条数，默认 10
     * @return 排行列表
     */
    public List<ProductRankVO> getProductRank(Long userId, String startTime, String endTime,
            String sortBy, Integer limit) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        int top = topLimit(limit);
        List<ProductRankVO> list = "quantity".equals(sortBy)
                ? statisticsMapper.selectProductRankByQuantity(range.start, range.end, top)
                : statisticsMapper.selectProductRankByAmount(range.start, range.end, top);
        for (int i = 0; i < list.size(); i++) {
            ProductRankVO item = list.get(i);
            item.setRank(i + 1);
            item.setQuantity(money(item.getQuantity()));
            item.setAmount(money(item.getAmount()));
        }
        return list;
    }

    /**
     * 农具租借利用率排行榜。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param limit 返回条数，默认 10
     * @return 排行列表
     */
    public List<ToolRankVO> getToolRank(Long userId, String startTime, String endTime, Integer limit) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        List<ToolRankVO> list = statisticsMapper.selectToolRank(range.start, range.end, topLimit(limit));
        for (int i = 0; i < list.size(); i++) {
            ToolRankVO item = list.get(i);
            item.setRank(i + 1);
            item.setRentCount(money(item.getRentCount()));
            item.setRentDays(money(item.getRentDays()));
        }
        return list;
    }

    /**
     * 合作社全局营收明细。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @return 收支与交易概览
     */
    public RevenueOverviewVO getRevenueOverview(Long userId, String startTime, String endTime) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);

        BigDecimal productIncome = money(
                statisticsMapper.sumApprovedReservationAmount(range.start, range.end));
        BigDecimal toolIncome = money(statisticsMapper.sumApprovedRentalAmount(range.start, range.end));
        BigDecimal purchaseExpense = money(statisticsMapper.sumPurchaseAmount(range.start, range.end));
        BigDecimal reliefExpense = money(statisticsMapper.sumReliefAmount(range.start, range.end));
        BigDecimal totalIncome = productIncome.add(toolIncome);
        BigDecimal totalExpense = purchaseExpense.add(reliefExpense);

        RevenueOverviewVO vo = new RevenueOverviewVO();
        vo.setProductIncome(productIncome);
        vo.setToolIncome(toolIncome);
        vo.setTotalIncome(totalIncome);
        vo.setPurchaseExpense(purchaseExpense);
        vo.setReliefExpense(reliefExpense);
        vo.setTotalExpense(totalExpense);
        vo.setNetProfit(totalIncome.subtract(totalExpense));
        vo.setTransactionCount(statisticsMapper.countApprovedReservations(range.start, range.end)
                + statisticsMapper.countApprovedRentals(range.start, range.end)
                + statisticsMapper.countPurchases(range.start, range.end));
        vo.setActiveFarmers(statisticsMapper.countActiveFarmers(range.start, range.end));
        return vo;
    }

    /**
     * 农户净收益排行，支持按姓名或手机号模糊搜索。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param sortOrder 排序方向：asc/desc
     * @param keyword 姓名或手机号关键字
     * @param page 页码
     * @param size 每页条数
     * @return 分页后的农户收益列表
     */
    public PageResultVO<FarmerProfitVO> getFarmerProfitRank(Long userId, String startTime,
            String endTime, String sortOrder, String keyword, int page, int size) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        String search = keyword == null || keyword.isBlank() ? null : keyword.trim();
        List<FarmerProfitVO> list = statisticsMapper.selectFarmerProfits(range.start, range.end, search);
        if ("asc".equals(sortOrder)) {
            Collections.reverse(list);
        }
        list.forEach(this::normalizeProfit);
        return paginate(list, page, size);
    }

    /**
     * 单农户收支全明细。
     *
     * @param userId 当前登录管理员 ID
     * @param farmerId 农户 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @return 农户信息、收支汇总与分类明细
     */
    public ProfitDetailVO getFarmerProfitDetail(Long userId, Long farmerId, String startTime,
            String endTime) {
        requireAdmin(userId);
        User farmer = userMapper.selectById(farmerId);
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            throw new BusinessException(404, "农户不存在");
        }
        DateRange range = resolveRange(startTime, endTime);

        ProfitDetailVO vo = new ProfitDetailVO();
        vo.setFarmer(farmer);
        FarmerProfitVO summary = statisticsMapper.selectFarmerProfit(farmerId, range.start, range.end);
        if (summary != null) {
            normalizeProfit(summary);
            vo.setPurchaseIncome(summary.getPurchaseIncome());
            vo.setReservationExpense(summary.getReservationExpense());
            vo.setRentalExpense(summary.getRentalExpense());
            vo.setNetProfit(summary.getNetProfit());
            vo.setTransactionCount(summary.getTransactionCount());
        }

        List<ProfitItemVO> purchases = statisticsMapper.selectPurchaseItems(farmerId,
                range.start, range.end);
        List<ProfitItemVO> reservations = statisticsMapper.selectReservationItems(farmerId,
                range.start, range.end);
        List<ProfitItemVO> rentals = statisticsMapper.selectRentalItems(farmerId,
                range.start, range.end);
        List<ProfitItemVO> reliefs = statisticsMapper.selectReliefItems(farmerId,
                range.start, range.end);
        for (List<ProfitItemVO> items : List.of(purchases, reservations, rentals, reliefs)) {
            items.forEach(item -> item.setAmount(money(item.getAmount())));
        }
        vo.setPurchases(purchases);
        vo.setReservations(reservations);
        vo.setRentals(rentals);
        vo.setReliefs(reliefs);
        vo.setReliefAmount(money(reliefs.stream().map(ProfitItemVO::getAmount)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)));
        return vo;
    }

    /**
     * 低收益与亏损农户名单，用于发放救助金参考。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param threshold 净收益阈值，低于该值即入选，默认 500 元
     * @return 按净收益从低到高排列的农户列表
     */
    public List<FarmerProfitVO> getPoorFarmers(Long userId, String startTime, String endTime,
            BigDecimal threshold) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        BigDecimal limit = threshold == null ? DEFAULT_POOR_THRESHOLD : threshold;
        List<FarmerProfitVO> list = new ArrayList<>(
                statisticsMapper.selectFarmerProfits(range.start, range.end, null));
        list.removeIf(item -> item.getTransactionCount() <= 0
                || item.getNetProfit() == null
                || item.getNetProfit().compareTo(limit) >= 0);
        list.forEach(this::normalizeProfit);
        list.sort(Comparator.comparing(FarmerProfitVO::getNetProfit));
        return list;
    }

    /**
     * 月度业务与营收趋势，固定返回 12 个月。
     *
     * @param userId 当前登录管理员 ID
     * @param year 年份，默认当年
     * @param type 前端主序列类型 order/revenue；返回数据同时包含订单量与营收指标
     * @return 12 个月的订单量、收入、支出与净利润
     */
    public List<MonthlyTrendVO> getMonthlyTrend(Long userId, Integer year, String type) {
        requireAdmin(userId);
        int targetYear = year == null || year <= 0 ? LocalDate.now().getYear() : year;
        Map<Integer, BigDecimal> income = toMonthMap(statisticsMapper.selectMonthlyIncome(targetYear));
        Map<Integer, BigDecimal> expense = toMonthMap(statisticsMapper.selectMonthlyExpense(targetYear));
        Map<Integer, BigDecimal> orders = toMonthMap(statisticsMapper.selectMonthlyOrderCount(targetYear));

        List<MonthlyTrendVO> list = new ArrayList<>(12);
        for (int month = 1; month <= 12; month++) {
            MonthlyTrendVO item = new MonthlyTrendVO();
            item.setMonth(month);
            item.setOrderCount(orders.getOrDefault(month, BigDecimal.ZERO).longValue());
            item.setIncome(money(income.get(month)));
            item.setExpense(money(expense.get(month)));
            item.setProfit(money(income.get(month)).subtract(money(expense.get(month))));
            list.add(item);
        }
        return list;
    }

    /**
     * 收入或支出的分类占比。
     *
     * @param userId 当前登录管理员 ID
     * @param startTime 统计起点
     * @param endTime 统计终点
     * @param dimension 维度：income/expense
     * @return 各分类金额与占比
     */
    public List<CategoryDistributionVO> getCategoryDistribution(Long userId, String startTime,
            String endTime, String dimension) {
        requireAdmin(userId);
        DateRange range = resolveRange(startTime, endTime);
        List<CategoryDistributionVO> list = new ArrayList<>();
        if ("expense".equals(dimension)) {
            list.add(distributionItem("农产品收购", money(
                    statisticsMapper.sumPurchaseAmount(range.start, range.end))));
            list.add(distributionItem("救助金发放", money(
                    statisticsMapper.sumReliefAmount(range.start, range.end))));
        } else {
            list.add(distributionItem("农资销售", money(
                    statisticsMapper.sumApprovedReservationAmount(range.start, range.end))));
            list.add(distributionItem("农具租借", money(
                    statisticsMapper.sumApprovedRentalAmount(range.start, range.end))));
        }
        BigDecimal total = list.stream().map(CategoryDistributionVO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        for (CategoryDistributionVO item : list) {
            item.setRatio(percent(item.getAmount(), total));
        }
        return list;
    }

    private CategoryDistributionVO distributionItem(String name, BigDecimal amount) {
        CategoryDistributionVO item = new CategoryDistributionVO();
        item.setName(name);
        item.setAmount(amount);
        return item;
    }

    private Map<Integer, BigDecimal> toMonthMap(List<MonthValueVO> rows) {
        Map<Integer, BigDecimal> map = new HashMap<>();
        for (MonthValueVO row : rows) {
            if (row.getMonth() != null) {
                map.put(row.getMonth(), row.getValue() == null ? BigDecimal.ZERO : row.getValue());
            }
        }
        return map;
    }

    private void normalizeProfit(FarmerProfitVO item) {
        item.setPurchaseIncome(money(item.getPurchaseIncome()));
        item.setReservationExpense(money(item.getReservationExpense()));
        item.setRentalExpense(money(item.getRentalExpense()));
        item.setNetProfit(money(item.getNetProfit()));
    }

    private DateRange resolveRange(String startTime, String endTime) {
        Date start = DateRangeUtil.parse(startTime, false);
        Date end = DateRangeUtil.parse(endTime, true);
        if (start == null) {
            start = DateRangeUtil.defaultStart();
        }
        if (end == null) {
            end = new Date();
        }
        if (start.after(end)) {
            throw new BusinessException(400, "开始时间不能晚于结束时间");
        }
        return new DateRange(start, end);
    }

    private int topLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return DEFAULT_TOP_LIMIT;
        }
        return Math.min(limit, MAX_TOP_LIMIT);
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }

    private static BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal hours(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(1) : value.setScale(1, RoundingMode.HALF_UP);
    }

    private static BigDecimal percent(long numerator, long denominator) {
        return percent(BigDecimal.valueOf(numerator), BigDecimal.valueOf(denominator));
    }

    private static BigDecimal percent(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.signum() <= 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return numerator.multiply(BigDecimal.valueOf(100))
                .divide(denominator, 1, RoundingMode.HALF_UP);
    }

    private static <T> PageResultVO<T> paginate(List<T> all, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        int from = Math.min((safePage - 1) * safeSize, all.size());
        int to = Math.min(from + safeSize, all.size());
        return new PageResultVO<>(all.size(), new ArrayList<>(all.subList(from, to)));
    }

    /** 统计时间范围。 */
    private static final class DateRange {
        private final Date start;
        private final Date end;

        private DateRange(Date start, Date end) {
            this.start = start;
            this.end = end;
        }
    }
}
