package com.sky.mapper;

import com.sky.entity.OrderDetail;
import com.sky.vo.SalesTop10ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderDetailMapper {
    /**
     * 批量插入
     * @param detailList
     */
    void insertBatch(List<OrderDetail> detailList);

    /**
     * 根据ID查询订单详情
     * @param id
     * @return
     */
    @Select("select * from order_detail where order_id = #{id}")
    List<OrderDetail> getByOrderId(Long id);

    /**
     * 查询销量排名top10
     * @param begin
     * @param end
     * @return
     */
    List<Map<String,Object>> queryTopTen(String begin, String end);

}
