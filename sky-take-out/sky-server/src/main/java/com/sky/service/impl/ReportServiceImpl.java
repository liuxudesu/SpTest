package com.sky.service.impl;

import com.sky.entity.Dish;
import com.sky.mapper.OrderDetailMapper;
import com.sky.service.ReportService;
import com.sky.vo.SalesTop10ReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;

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


}
