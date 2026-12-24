package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 自定义定时任务类
 */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 每分钟处理支付超时订单：
     * 下单超过 15 分钟，仍然待付款，则自动取消。
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrder() {
        log.info("开始处理支付超时订单：{}", LocalDateTime.now());

        LocalDateTime time = LocalDateTime.now().minusMinutes(15);
        List<Orders> ordersList = orderMapper.getByStatusAndOrdertimeLT(Orders.PENDING_PAYMENT, time);

        if (ordersList == null || ordersList.isEmpty()) {
            return;
        }

        for (Orders dbOrder : ordersList) {
            Orders update = new Orders();
            update.setId(dbOrder.getId());
            update.setStatus(Orders.CANCELLED);
            update.setCancelReason("支付超时，自动取消");
            update.setCancelTime(LocalDateTime.now());
            orderMapper.update(update);
        }
        log.info("支付超时订单处理结束，共处理 {} 单", ordersList.size());
    }

    /**
     * 派送中状态的订单处理
     * 对于一直处于派送中状态的订单，自动修改状态为已完成
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processDeliveryOrder(){
        log.info("处理派送中订单：{}", new Date());

        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.getByStatusAndOrdertimeLT(Orders.DELIVERY_IN_PROGRESS, time);

        if (ordersList == null || ordersList.isEmpty()) {
            return;
        }

        ordersList.forEach(order -> {
            Orders update = new Orders();
            update.setId(order.getId());
            update.setStatus(Orders.COMPLETED);
            update.setDeliveryTime(LocalDateTime.now());
            orderMapper.update(update);
        });
        log.info("派送中订单处理结束，共处理 {} 单", ordersList.size());
    }
}
