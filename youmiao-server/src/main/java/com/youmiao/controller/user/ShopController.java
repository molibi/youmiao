package com.youmiao.controller.user;


import com.youmiao.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("userShopController")
@RequestMapping("/user/shop")
@Slf4j
@Tag(name = "店铺管理")
public class ShopController {

    public static final String KEY = "shopStatus";

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 获取店铺状态（Redis 不可用时兜底为营业中，避免影响用户浏览）
     */
    @GetMapping("/status")
    @Operation(summary = "获取店铺状态")
    public Result<Integer> getStatus(){
        Integer status = null;
        try {
            status = (Integer) redisTemplate.opsForValue().get(KEY);
        } catch (Exception e) {
            log.warn("读取店铺营业状态失败，使用默认状态：{}", e.getMessage());
        }
        if (status == null) {
            status = 1; // 默认营业中，避免自动拆箱报 NPE
        }

        log.info("获取店铺状态：{}",status== 1?"营业中":"打烊中");

        return Result.success(status);
    }




}
