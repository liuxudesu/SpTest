package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private DishMapper dishMapper;

    /**
     * 查询今日运营数据
     * @return
     */
    @Override
    public BusinessDataVO businessData() {
        BusinessDataVO  vo = new BusinessDataVO();
        LocalDate today = LocalDate.now();
        LocalDateTime begin = today.atStartOfDay();
        //新增用户数
        vo.setNewUsers(userMapper.selectNewUsers(begin));
        //营业额
        vo.setTurnover(orderMapper.selectTurnover(begin));
        //有效订单数
        Integer validOrderCount = orderMapper.selectValidOrderCount(begin);
        vo.setValidOrderCount(validOrderCount);
        //今日订单数
        Integer totalOrderCount = orderMapper.selectTotalOrderCount(begin);
        //订单完成率
        //避免总数为0算数报错
        if (totalOrderCount != null && totalOrderCount > 0) {
            vo.setOrderCompletionRate(validOrderCount * 1.0 / totalOrderCount);
        } else {
            vo.setOrderCompletionRate(0.0);
        }
        //平均客单价
        vo.setUnitPrice(orderMapper.selectUnitPrice(begin));
        return vo;
    }

    /**
     * 查询套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO overviewSetmeals() {
        SetmealOverViewVO vo = new SetmealOverViewVO();

        //已停售数量
        vo.setDiscontinued(setmealMapper.queryByStatus(0));
        //已启售数量
        vo.setSold(setmealMapper.queryByStatus(1));
        return vo;
    }

    /**
     * 查询菜品总览
     * @return
     */
    @Override
    public DishOverViewVO overviewDishes() {
        DishOverViewVO vo = new DishOverViewVO();

        //已启售数量
        vo.setSold(dishMapper.queryByStatus(1));
        //已停售数量
        vo.setDiscontinued(dishMapper.queryByStatus(0));
        return vo;
    }

    /**
     * 查询订单管理数据
     * @return
     */
    @Override
    public OrderOverViewVO overviewOrders() {
        OrderOverViewVO vo = new OrderOverViewVO();

        //待接单数量
        vo.setWaitingOrders(orderMapper.queryStatisticsByStatus(Orders.TO_BE_CONFIRMED));

        //待派送数量
        vo.setDeliveredOrders(orderMapper.queryStatisticsByStatus(Orders.CONFIRMED));

        //已完成数量
        vo.setCompletedOrders(orderMapper.queryStatisticsByStatus(Orders.COMPLETED));

        //已取消数量
        vo.setCancelledOrders(orderMapper.queryStatisticsByStatus(Orders.CANCELLED));

        //全部订单
        vo.setAllOrders(orderMapper.queryAll());

        return vo;
    }
}
