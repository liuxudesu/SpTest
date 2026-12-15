package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private ShoppingCartService shoppingCartService;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;


    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    @Override
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        //获取当前用户信息
        Long userId = BaseContext.getCurrentId();
        //获取当前用户购物车信息
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> cartList = shoppingCartMapper.selecthoppingCartByUserId(shoppingCart);
        //判断当前传递商品是否存在于购物车,如果查询出的数据不为空,则表示此商品或此套餐已存在于购物车中
        if(cartList != null && cartList.size() > 0){
            //存在
            shoppingCart = cartList.get(0);
            shoppingCart.setNumber(shoppingCart.getNumber() + 1);
            shoppingCartService.update(shoppingCart);
        }else {
            //不存在,新增购物车信息
            if(shoppingCartDTO.getDishId() != null){
                //将菜品信息添加到购物车
                shoppingCart.setDishId(shoppingCartDTO.getDishId());
                Dish dish = dishMapper.getById(shoppingCartDTO.getDishId());
                shoppingCart.setName(dish.getName());
                shoppingCart.setImage(dish.getImage());
                shoppingCart.setAmount(dish.getPrice());
                shoppingCart.setNumber(1);
                shoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartService.insert(shoppingCart);
            }else  {
                //将套餐信息添加到购物车
                Setmeal setmeal = setmealMapper.querySetMealById(shoppingCartDTO.getSetmealId());
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setAmount(setmeal.getPrice());
                shoppingCart.setNumber(1);
                shoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartService.insert(shoppingCart);
            }
        }
    }

    /**
     * 更新购物车
     * @param shoppingCart
     */
    @Override
    public void update(ShoppingCart shoppingCart) {
        shoppingCartMapper.update(shoppingCart);
    }

    /**
     * 新增购物车
     * @param shoppingCart
     */
    @Override
    public void insert(ShoppingCart shoppingCart) {
        shoppingCartMapper.insert(shoppingCart);
    }

    /**
     *查看购物车
     * @return
     */
    @Override
    public List<ShoppingCart> showShoppingCart() {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> carts = shoppingCartMapper.selecthoppingCartByUserId(shoppingCart);
        return carts;
    }

    /**
     * 清空购物车
     */
    @Override
    public void deleteBatch() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteByUserId(userId);
    }

    /**
     * 删除购物车中一个商品
     * @param shoppingCartDTO
     */
    @Override
    public void deleteShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());

        //查询当前菜品或者套餐内容
        List<ShoppingCart> list = shoppingCartMapper.selecthoppingCartByUserId(shoppingCart);
        if (list != null && !list.isEmpty()) {
            ShoppingCart exist = list.get(0);
            if (exist.getNumber() > 1) {
                //数量大于1时数量减1,保留菜品或者套餐
                exist.setNumber(exist.getNumber() - 1);
                shoppingCartMapper.update(exist);
            } else {
                //数量为1直接删除
                shoppingCartMapper.deleteShoppingCart(exist.getId());
            }
        }else {
            throw new DeletionNotAllowedException(MessageConstant.SHOPPING_CART_IS_NULL_NOT_DELETE);
        }
    }
}
