package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 查询销量排名top10接口
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO topTen(String begin, String end) {
        SalesTop10ReportVO vo = new SalesTop10ReportVO();
        List<Map<String,Object>> list = orderDetailMapper.queryTopTen(begin,end);

        StringBuilder  name = new StringBuilder(),total = new StringBuilder();

        //拼接商品名称列表和销量列表
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> row = list.get(i);
            if (i > 0) {
                name.append(",");
                total.append(",");
            }
            name.append(row.get("name"));
            total.append(row.get("total"));
        }

        //商品名称列表，以逗号分隔
        vo.setNameList(name.toString());
        //销量列表，以逗号分隔
        vo.setNumberList(total.toString());
        return vo;
    }

    /**
     * 营业额统计接口
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO turnoverStatistics(String begin, String end) {
        TurnoverReportVO vo = new TurnoverReportVO();

        LocalDate startDate = LocalDate.parse(begin);
        LocalDate endDate = LocalDate.parse(end);

        StringBuilder date = new StringBuilder();
        StringBuilder turnover = new StringBuilder();

        LocalDate day = startDate;
        boolean first = true;
        while (!day.isAfter(endDate)) {
            LocalDateTime dayBegin = day.atStartOfDay();
            LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
            Double dailyTurnover = orderMapper.selectTurnoverByDay(Orders.COMPLETED, dayBegin, dayEnd);

            if (!first) {
                date.append(",");
                turnover.append(",");
            }
            first = false;
            //yyyy-MM-dd
            date.append(day);
            //没订单就是 0.0
            turnover.append(dailyTurnover);

            day = day.plusDays(1);
        }


        //日期，以逗号分隔
        vo.setDateList(date.toString());

        //营业额，以逗号分隔
        vo.setTurnoverList(turnover.toString());

        return vo;
    }

    /**
     * 用户统计接口
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userStatistics(String begin, String end) {
        UserReportVO vo = new UserReportVO();

        LocalDate startDate = LocalDate.parse(begin);
        LocalDate endDate = LocalDate.parse(end);

        StringBuilder date = new StringBuilder();
        StringBuilder totalUser = new StringBuilder();
        StringBuilder newUser = new StringBuilder();

        LocalDate day = startDate;
        boolean first = true;
        while (!day.isAfter(endDate)) {
            LocalDateTime dayBegin = day.atStartOfDay();
            LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
            Integer dailyUser = userMapper.selectDailyUsers(dayBegin, dayEnd);
            Integer total = userMapper.selectTotalUsers(dayEnd);

            if (!first) {
                date.append(",");
                totalUser.append(",");
                newUser.append(",");
            }
            first = false;
            //yyyy-MM-dd
            date.append(day);

            //没新用户就是 0
            newUser.append(dailyUser == null ? 0 : dailyUser);

            //没用户就是 0
            totalUser.append(total == null ? 0 : total);

            day = day.plusDays(1);
        }

        //日期，以逗号分隔
        vo.setDateList(date.toString());
        //用户总量，以逗号分隔
        vo.setTotalUserList(totalUser.toString());
        //新增用户，以逗号分隔
        vo.setNewUserList(newUser.toString());

        return vo;
    }

    /**
     * 订单统计接口
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO ordersStatistics(String begin, String end) {
        OrderReportVO vo = new OrderReportVO();

        LocalDate startDate = LocalDate.parse(begin);
        LocalDate endDate = LocalDate.parse(end);

        StringBuilder date = new StringBuilder();
        StringBuilder order = new StringBuilder();
        StringBuilder validOrder = new StringBuilder();


        LocalDate day = startDate;
        boolean first = true;
        while (!day.isAfter(endDate)) {
            LocalDateTime dayBegin = day.atStartOfDay();
            LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
            Integer dailyValidOrder = orderMapper.queryDailyStatisticsByStatus(Orders.COMPLETED, dayBegin, dayEnd);
            Integer dailyOrder = orderMapper.queryDailyStatistics( dayBegin, dayEnd);

            if (!first) {
                date.append(",");
                order.append(",");
                validOrder.append(",");
            }
            first = false;
            //yyyy-MM-dd
            date.append(day);

            //没订单就是 0
            order.append(dailyOrder == null ? 0 : dailyOrder);

            //没有效订单就是 0
            validOrder.append(dailyValidOrder == null ? 0 : dailyValidOrder);

            day = day.plusDays(1);
        }

        //日期，以逗号分隔
        vo.setDateList(date.toString());
        //每日订单数，以逗号分隔
        vo.setOrderCountList(order.toString());
        //每日有效订单数，以逗号分隔
        vo.setValidOrderCountList(validOrder.toString());
        //订单总数
        Integer TotalOrderCount = orderMapper.queryDailyStatistics(startDate.atStartOfDay(),endDate.atStartOfDay());
        vo.setTotalOrderCount(TotalOrderCount);
        //有效订单数
        Integer ValidOrderCount = orderMapper.queryDailyStatisticsByStatus(Orders.COMPLETED, startDate.atStartOfDay(),endDate.atStartOfDay());
        vo.setValidOrderCount(ValidOrderCount);
        //订单完成率
        vo.setOrderCompletionRate(ValidOrderCount > 0 ? ValidOrderCount * 1.0/TotalOrderCount : 0.0);


        return vo;
    }

}
