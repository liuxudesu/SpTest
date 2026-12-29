package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * 数据统计相关接口
 */
@RestController
@RequestMapping("/admin/report")
@Slf4j
@Api(tags = "数据统计相关接口")
public class ReportController {

    @Autowired
    private ReportService reportService;


    /**
     * 查询销量排名top10接口
     */
    @GetMapping("/top10")
    @ApiOperation("查询销量排名top10")
    public Result<SalesTop10ReportVO> topTen(@RequestParam String begin, @RequestParam String end) {
        log.info("查询销量排名top10");
        SalesTop10ReportVO vo = reportService.topTen(begin,end);
        return Result.success(vo);
    }

    /**
     * 营业额统计接口
     */
    @GetMapping("/turnoverStatistics")
    @ApiOperation("营业额统计")
    public Result<TurnoverReportVO> turnoverStatistics(@RequestParam String begin, @RequestParam String end) {
        log.info("营业额统计");
        TurnoverReportVO vo = reportService.turnoverStatistics(begin,end);
        return Result.success(vo);
    }

    /**
     * 用户统计接口
     */
    @GetMapping("/userStatistics")
    @ApiOperation("用户统计")
    public Result<UserReportVO> userStatistics(@RequestParam String begin, @RequestParam String end) {
        log.info("用户统计");
        UserReportVO vo = reportService.userStatistics(begin,end);
        return Result.success(vo);
    }

    /**
     * 订单统计接口
     */
    @GetMapping("/ordersStatistics")
    @ApiOperation("订单统计")
    public Result<OrderReportVO> ordersStatistics(@RequestParam String begin, @RequestParam String end) {
        log.info("订单统计");
        OrderReportVO vo = reportService.ordersStatistics(begin,end);
        return Result.success(vo);
    }

    /**
     * 导出Excel报表接口
     */
    @GetMapping("/export")
    @ApiOperation("导出Excel报表")
    public void export(HttpServletResponse response) throws IOException {
        log.info("导出Excel报表");
        reportService.export(response);
    }

}
