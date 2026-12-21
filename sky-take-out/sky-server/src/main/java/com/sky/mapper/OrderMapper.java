package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.Orders;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    /**
     * 用户下单
     * @param orders
     */
    @AutoFill(OperationType.INSERT)
    void insert(Orders orders);
}
