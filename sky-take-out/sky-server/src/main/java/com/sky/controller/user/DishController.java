package com.sky.controller.user;

import com.alibaba.fastjson.JSON;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * C端-菜品浏览接口
 */
@RestController("DishUserController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询菜品及口味
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result getByCategoryId(@RequestParam Long categoryId) {
        log.info("根据分类id查询菜品:{}",categoryId);
        String key = "dish_" + categoryId;

        //查缓存
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);
        if (list != null && !list.isEmpty()) {
            // 命中,直接返回
            return Result.success(list);
        }
        //不存在
        List<DishVO> list1 =dishService.getByCategoryIdWithFlavor(categoryId);
        //储存到缓存中
        redisTemplate.opsForValue().set(key,list1);
        //返回数据
        return Result.success(list1);
    }

}
