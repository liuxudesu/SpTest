package com.sky.service;

import com.sky.entity.Setmeal;

import java.util.List;

public interface SetmealService {
    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    List<Setmeal> queryByCategoryId(String categoryId);
}
