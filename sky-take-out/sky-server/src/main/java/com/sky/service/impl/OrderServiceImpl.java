package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 用户下单
     *
     * @param dto
     * @return
     */
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO dto) {
        Long userId = BaseContext.getCurrentId();

        //1.校验地址
        AddressBook addressBook = addressBookMapper.queryById(dto.getAddressBookId());
        if (addressBook == null) {
            //抛出异常,用户地址为空，不能下单
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //2.校验购物车 是否为空
        ShoppingCart query = new ShoppingCart();
        query.setUserId(userId);

        List<ShoppingCart> cartList = shoppingCartMapper.selecthoppingCartByUserId(query);
        if (cartList == null || cartList.isEmpty()) {
            //抛出异常,购物车数据为空，不能下单
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //3.插入订单数据
        Orders orders = new Orders();
        //数据拷贝
        BeanUtils.copyProperties(dto, orders);
        //设置用户ID
        orders.setUserId(userId);
        //设置下单时间
        orders.setOrderTime(LocalDateTime.now());
        //设置订单状态,待付款
        orders.setStatus(Orders.PENDING_PAYMENT);
        //设置支付状态,未付款
        orders.setPayStatus(Orders.UN_PAID);
        //设置订单号,将自带的时间设置为当前订单号
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        //设置手机号
        orders.setPhone(addressBook.getPhone());
        //设置收货人
        orders.setConsignee(addressBook.getConsignee());
        //设置用户姓名
        orders.setUserName(addressBook.getConsignee());
        //设置详细地址信息
        orders.setAddress(addressBook.getProvinceName() + addressBook.getCityName()
                + addressBook.getDistrictName() + addressBook.getDetail());
        //插入订单表数据
        orderMapper.insert(orders);

        //4.插入订单明细
        List<OrderDetail> detailList = new ArrayList<>();
        for (ShoppingCart cart : cartList) {
            OrderDetail detail = new OrderDetail();
            //属性拷贝
            BeanUtils.copyProperties(cart, detail);
            detail.setOrderId(orders.getId());
            detailList.add(detail);
        }
        orderDetailMapper.insertBatch(detailList);

        //5.清空购物车
        shoppingCartMapper.deleteByUserId(userId);

        //6.返回数据 OrderSubmitVO
        OrderSubmitVO orderSubmitVO = new OrderSubmitVO();
        //组装数据 下单时间
        orderSubmitVO.setOrderTime(orders.getOrderTime());
        //订单金额
        orderSubmitVO.setOrderAmount(orders.getAmount());
        //订单号
        orderSubmitVO.setOrderNumber(orders.getNumber());
        //订单ID
        orderSubmitVO.setId(orders.getId());
        //返回组装的数据
        return orderSubmitVO;
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO queryOrderDetailById(Long id) {

        //查询订单
        Orders orders = orderMapper.queryById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //查询订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        //封装
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    /**
     * 历史订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult queryHistoryOrder(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());

        Page<OrderVO> page = orderMapper.pageQuery(ordersPageQueryDTO);
        for (OrderVO orderVO : page.getResult()) {
            //订单详细
            orderVO.setOrderDetailList(orderDetailMapper.getByOrderId(orderVO.getId()));
        }
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 订单支付
     * @param dto
     * @return
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO dto) {
        Orders ordersDB = orderMapper.getByNumber(dto.getOrderNumber());
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        //设置订单状态为待接单
        orders.setStatus(Orders.TO_BE_CONFIRMED);
        //设置支付状态为已支付
        orders.setPayStatus(Orders.PAID);
        //设置支付时间
        orders.setCheckoutTime(LocalDateTime.now());
        orderMapper.update(orders);

        // 支付成功，向管理端推送来单提醒
        Map<String, Object> map = new HashMap<>();
        // 1：来单提醒；2：客户催单
        map.put("type", 1);
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号：" + ordersDB.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));

        OrderPaymentVO vo = new OrderPaymentVO();
        vo.setPackageStr(String.valueOf(Orders.PAID));   // "1"
        return vo;

    }

    /**
     * 再来一单
     * @param id
     */
    @Override
    public void repetition(Long id) {
        Long userId = BaseContext.getCurrentId();
        //查询订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        //逐条转成购物车并插入
        for (OrderDetail detail : orderDetailList) {
            ShoppingCart cart = new ShoppingCart();
            //忽略id,让购物车自己生成id
            BeanUtils.copyProperties(detail, cart, "id");
            cart.setUserId(userId);
            cart.setCreateTime(LocalDateTime.now());
            //插入到购物车
            shoppingCartMapper.insert(cart);
        }
    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    public void cancel(Long id) {
        //查询订单
        Orders ordersDB = orderMapper.queryById(id);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        //只有待付款和待接单能直接取消,其余均需联系商家
        if (ordersDB.getStatus() > Orders.TO_BE_CONFIRMED) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        //设置订单状态为已取消
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户取消");
        orders.setCancelTime(LocalDateTime.now());
        orders.setId(id);

        //待接单说明已付款,标记退款
        if (ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            //标记支付状态为退款
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);
    }

    /**
     * 管理端取消订单
     * @param dto
     */
    @Override
    public void adminCancel(OrdersCancelDTO dto) {
        //查询订单
        Orders ordersDB = orderMapper.queryById(dto.getId());
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(dto, orders);
        //设置订单状态为已取消
        orders.setStatus(Orders.CANCELLED);
        //设置取消时间
        orders.setCancelTime(LocalDateTime.now());
        //如果已付款,标记退款
        if (Orders.PAID.equals(ordersDB.getPayStatus())) {
            //标记支付状态为退款
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);
    }

    /**
     * 订单搜索
     * @param dto
     * @return
     */
    @Override
    public PageResult pageQuery(OrdersPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(),dto.getPageSize());
        //查询订单
        Page<OrderVO> page = orderMapper.pageQuery(dto);
        for (OrderVO orderVO : page.getResult()) {
            //订单详细
            orderVO.setOrderDetailList(orderDetailMapper.getByOrderId(orderVO.getId()));
        }
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 接单
     * @param dto
     */
    @Override
    public void confirm(OrdersConfirmDTO dto) {
        //查询订单
        Orders ordersDB = orderMapper.queryById(dto.getId());
        //只有待接单状态可以接单
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(dto, orders);
        //设置订单状态为3已接单
        orders.setStatus(Orders.CONFIRMED);
        orderMapper.update(orders);
    }

    /**
     * 拒单
     * @param dto
     */
    @Override
    public void reject(OrdersRejectionDTO dto) {
        //查询订单
        Orders ordersDB = orderMapper.queryById(dto.getId());
        //只有待接单状态可以拒单
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(dto, orders);
        //设置订单状态为已取消
        orders.setStatus(Orders.CANCELLED);
        //设置取消时间
        orders.setCancelTime(LocalDateTime.now());
        if (Orders.PAID.equals(ordersDB.getPayStatus())) {
            //标记支付状态为退款
            orders.setPayStatus(Orders.REFUND);
        }
        orderMapper.update(orders);
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    public void delivery(Long id) {
        //查询状态
        Orders ordersDB = orderMapper.queryById(id);
        //只有状态是已接单才可以派送
        if (ordersDB == null || !Orders.CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        orders.setId(id);
        //设置订单状态为派送中
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        orderMapper.update(orders);
    }

    /**
     * 完成订单
     * @param id
     */
    @Override
    public void complete(Long id) {
        //查询状态
        Orders ordersDB = orderMapper.queryById(id);
        //只有状态是派送中才可以完成
        if (ordersDB == null || !Orders.DELIVERY_IN_PROGRESS.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        orders.setId(id);
        //设置订单状态为完成
        orders.setStatus(Orders.COMPLETED);
        //设置订单送达时间
        orders.setDeliveryTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    @Override
    public OrderStatisticsVO statistics() {
        OrderStatisticsVO vo = new OrderStatisticsVO();
        //设置待接单数量
        vo.setToBeConfirmed(orderMapper.queryStatisticsByStatus(Orders.TO_BE_CONFIRMED));
        //设置待派送数量
        vo.setConfirmed(orderMapper.queryStatisticsByStatus(Orders.CONFIRMED));
        //设置派送中数量
        vo.setDeliveryInProgress(orderMapper.queryStatisticsByStatus(Orders.DELIVERY_IN_PROGRESS));

        return vo;
    }

    /**
     * 催单
     * @param id
     */
    @Override
    public void reminder(Long id) {
        // 查询订单是否存在
        Orders ordersDB = orderMapper.queryById(id);

        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Map map = new HashMap();
        //通知类型 1来单提醒 2客户催单
        map.put("orderId", id);
        map.put("type", 2);
        map.put("content","订单号:" + ordersDB.getNumber());

        webSocketServer.sendToAllClient(JSON.toJSONString(map));

    }

}
