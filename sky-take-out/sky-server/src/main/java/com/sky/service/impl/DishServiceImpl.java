package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.models.auth.In;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 新增菜品
     * @param dishDTO
     */
    @Override
    @Transactional
    public void addDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        //向dish表插入数据
        dishMapper.addDish(dish);
        //获取主键值
        Long id = dish.getId();
        //新增口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            //向口味表插入n条
            flavors.forEach(flavor -> {
                flavor.setDishId(dish.getId());
            });
            //批量插入口味数据
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 批量删除菜品
     * @param ids
     */
    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //先判断要删除的菜品是否为起售中
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if(dish.getStatus()== StatusConstant.ENABLE){
                //如果起售中,抛出业务异常
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //再判断当前要删除的菜品是否存在于某个套餐中,存在则抛出异常
        for (Long id : ids) {
            List<Setmeal> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(id);
            if (setmealIds!= null && setmealIds.size() > 0) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
            }
        }
        for (Long id : ids) {
            //然后批量删除菜品信息
            dishMapper.deleteById(id);
            //然后批量删除口味信息
            dishFlavorMapper.deleteFlaovrByDishId(id);
        }
    }

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    @Override
    public DishDTO getById(Long id) {
        DishDTO dishDTO = new DishDTO();
        Dish dish = dishMapper.getById(id);
        BeanUtils.copyProperties(dish,dishDTO);
        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);
        dishDTO.setFlavors(flavors);
        return dishDTO;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> getByCategoryId(Long categoryId) {
        return dishMapper.getByCategoryId(categoryId);
    }

    /**
     * 菜品起售、停售
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Dish dish = new Dish();
        dish.setId(id);
        dish.setStatus(status);
        dishMapper.update(dish);
    }

    /**
     * 修改菜品
     * @param dishVO
     */
    @Transactional
    @Override
    public void editDish(DishVO dishVO) {
        Long dishId = dishVO.getId();
        List<DishFlavor> flavors = dishVO.getFlavors();
        Dish dish = new  Dish();
        BeanUtils.copyProperties(dishVO,dish);
        //修改菜品
        dishMapper.update(dish);
        //删除原先菜品口味
        dishFlavorMapper.deleteFlaovrByDishId(dishId);
        //新增菜品口味

        if (flavors != null && flavors.size() > 0) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishId);
            }
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 根据分类id查询菜品及口味
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> getByCategoryIdWithFlavor(Long categoryId) {
        List<Dish> dishes = dishMapper.getByCategoryId(categoryId);
        List<DishVO> dishVOs = new ArrayList<>();
        for (Dish dish : dishes) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish,dishVO);
            dishVO.setFlavors(dishFlavorMapper.getByDishId(dish.getId()));
            dishVOs.add(dishVO);
        }
        return dishVOs;
    }
}
