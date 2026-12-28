package com.sky.service.impl;

import com.sky.entity.Dish;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.service.ReportService;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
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


}
