package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.enumeration.OperationType;
import com.sky.vo.OrderVO;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 用户下单
     * @param orders
     */
    @AutoFill(OperationType.INSERT)
    void insert(Orders orders);

    /**
     * 根据ID查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders queryById(Long id);

    /**
     *历史订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<OrderVO> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     * @return
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 更新订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 根据状态查询订单数量
     * @return
     */
    @Select("select count(*) from orders where status = #{status}")
    Integer queryStatisticsByStatus(Integer status);

    /**
     * 根据订单状态和下单时间查询订单
     * @param status
     * @param orderTime
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrdertimeLT(Integer status, LocalDateTime orderTime);

    /**
     * 查询今日营业额
     * @param begin
     * @return
     */
    @Select("select sum(amount) from orders where order_time >= #{begin} and status = 5")
    Double selectTurnover(LocalDateTime begin);

    /**
     * 查询今日有效订单数
     * @param begin
     * @return
     */
    @Select("select count(*) from orders where order_time >= #{begin} and status = 5")
    Integer selectValidOrderCount(LocalDateTime begin);

    /**
     * 今日订单数
     * @param begin
     * @return
     */
    @Select("select count(*) from orders where order_time  >= #{begin}")
    Integer selectTotalOrderCount(LocalDateTime begin);

    /**
     * 平均客单价
     * @param begin
     * @return
     */
    @Select("select avg(amount) from orders where order_time >= #{begin} and status = 5")
    Double selectUnitPrice(LocalDateTime begin);

    /**
     * 查询全部订单数量
     * @return
     */
    @Select("select count(*) from orders")
    Integer queryAll();

    /**
     * 查询日营业额
     * @param status
     * @param begin
     * @param end
     * @return
     */
    @Select("select ifnull(sum(amount), 0) from orders where status = #{status} and order_time >= #{begin} and order_time < #{end}")
    Double selectTurnoverByDay(@Param("status") Integer status, @Param("begin") LocalDateTime begin,@Param("end") LocalDateTime end);

    /**
     * 根据状态查询一段时间内订单数量
     * @param status
     * @param begin
     * @param end
     * @return
     */
    @Select("select count(*) from orders where status = #{status} and order_time >= #{begin} and order_time < #{end}")
    Integer queryDailyStatisticsByStatus(Integer status,LocalDateTime begin,LocalDateTime end);

    /**
     * 查询一段时间内订单数量
     * @param begin
     * @param end
     * @return
     */
    @Select("select count(*) from orders where  order_time >= #{begin} and order_time < #{end}")
    Integer queryDailyStatistics(LocalDateTime begin,LocalDateTime end);
}
