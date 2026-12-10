package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/***
 * C端-店铺操作接口
 */
@RestController("ShopUserController")
@RequestMapping("/user/shop")
@Api(tags = "C端-店铺操作接口")
@Slf4j
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    //设置redis key 常量
    public static final String KEY = "SHOP_STATUS";



    /**
     * 查询店铺营业状态
     */
    @GetMapping("/status")
    @ApiOperation("查询店铺营业状态")
    public Result<Integer> getStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        log.info("查询店铺营业状态为：{}", status != null && status == 1 ? "营业中" : "打烊中");
        return Result.success(status);
    }
}
