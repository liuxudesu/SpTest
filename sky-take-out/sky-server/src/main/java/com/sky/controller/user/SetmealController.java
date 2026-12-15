package com.sky.controller.user;

import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *C端-套餐浏览接口
 */
@RestController("SetmealUserController")
@RequestMapping("/user/setmeal")
@Slf4j
@Api(tags = "C端-套餐浏览接口")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 根据分类id查询套餐
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询套餐")
    @Cacheable(cacheNames="setMealCache",key="#categoryId")
    public Result queryByType(@RequestParam String categoryId) {
        log.info("根据分类id查询套餐:{}",categoryId);
        List<Setmeal> setmeals = setmealService.queryByCategoryId(categoryId);
        return Result.success(setmeals);
    }

    /**
     * 根据套餐id查询包含的菜品
     */
    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的菜品")
    public Result queryById(@PathVariable String id) {
        log.info("根据套餐id查询包含的菜品:{}",id);
        List<DishItemVO> dishItemVOS = setmealService.queryById(id);
        return Result.success(dishItemVOS);
    }
}
