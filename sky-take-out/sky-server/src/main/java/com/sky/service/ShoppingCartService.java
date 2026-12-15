package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

public interface ShoppingCartService {

    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 更新购物车信息
     * @param shoppingCart
     */
    void update(ShoppingCart shoppingCart);

    /**
     * 新增购物车信息
     * @param shoppingCart
     */
    void insert(ShoppingCart shoppingCart);
}
