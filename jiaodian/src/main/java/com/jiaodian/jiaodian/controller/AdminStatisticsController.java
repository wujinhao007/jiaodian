package com.jiaodian.jiaodian.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.service.StatisticsService;
import com.jiaodian.jiaodian.vo.BusinessProgressVO;
import com.jiaodian.jiaodian.vo.CategoryDistributionVO;
import com.jiaodian.jiaodian.vo.DashboardVO;
import com.jiaodian.jiaodian.vo.FarmerProfitVO;
import com.jiaodian.jiaodian.vo.MonthlyTrendVO;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ProductRankVO;
import com.jiaodian.jiaodian.vo.ProfitDetailVO;
import com.jiaodian.jiaodian.vo.RevenueOverviewVO;
import com.jiaodian.jiaodian.vo.ReviewEfficiencyVO;
import com.jiaodian.jiaodian.vo.StockWarningVO;
import com.jiaodian.jiaodian.vo.ToolRankVO;

/** 管理员数据统计接口：概览、库存预警、业务分析、营收与趋势分布。 */
@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {
    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.success(statisticsService.getDashboard(userId, startTime, endTime));
    }

    @GetMapping("/stock-warning")
    public Result<PageResultVO<StockWarningVO>> stockWarning(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(statisticsService.listStockWarnings(userId, type, page, size));
    }

    @GetMapping("/business-progress")
    public Result<BusinessProgressVO> businessProgress(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String businessType) {
        return Result.success(
                statisticsService.getBusinessProgress(userId, startTime, endTime, businessType));
    }

    @GetMapping("/review-efficiency")
    public Result<ReviewEfficiencyVO> reviewEfficiency(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String businessType) {
        return Result.success(
                statisticsService.getReviewEfficiency(userId, startTime, endTime, businessType));
    }

    @GetMapping("/product-rank")
    public Result<List<ProductRankVO>> productRank(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) Integer limit) {
        return Result.success(
                statisticsService.getProductRank(userId, startTime, endTime, sortBy, limit));
    }

    @GetMapping("/tool-rank")
    public Result<List<ToolRankVO>> toolRank(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Integer limit) {
        return Result.success(statisticsService.getToolRank(userId, startTime, endTime, limit));
    }

    @GetMapping("/revenue-overview")
    public Result<RevenueOverviewVO> revenueOverview(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.success(statisticsService.getRevenueOverview(userId, startTime, endTime));
    }

    @GetMapping("/farmer-profit-rank")
    public Result<PageResultVO<FarmerProfitVO>> farmerProfitRank(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(statisticsService.getFarmerProfitRank(
                userId, startTime, endTime, sortOrder, keyword, page, size));
    }

    @GetMapping("/farmer/{id}/profit-detail")
    public Result<ProfitDetailVO> farmerProfitDetail(@RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.success(
                statisticsService.getFarmerProfitDetail(userId, id, startTime, endTime));
    }

    @GetMapping("/poor-farmers")
    public Result<List<FarmerProfitVO>> poorFarmers(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) BigDecimal threshold) {
        return Result.success(statisticsService.getPoorFarmers(userId, startTime, endTime, threshold));
    }

    @GetMapping("/monthly-trend")
    public Result<List<MonthlyTrendVO>> monthlyTrend(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String type) {
        return Result.success(statisticsService.getMonthlyTrend(userId, year, type));
    }

    @GetMapping("/category-distribution")
    public Result<List<CategoryDistributionVO>> categoryDistribution(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String dimension) {
        return Result.success(
                statisticsService.getCategoryDistribution(userId, startTime, endTime, dimension));
    }
}
