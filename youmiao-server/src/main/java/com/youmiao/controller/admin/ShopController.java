package com.youmiao.controller.admin;


import com.youmiao.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
@Tag(name = "店铺管理")
public class ShopController {


    public static final String KEY = "shopStatus";
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 设置店铺营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    @Operation(summary = "设置店铺营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置店铺状态：{}",status==1?"营业中":"打烊中");
        try {
            redisTemplate.opsForValue().set(KEY,status);
        } catch (Exception e) {
            log.warn("写入店铺营业状态失败（请检查 Redis）：{}", e.getMessage());
            return Result.error("店铺状态保存失败，请确认 Redis 服务已启动");
        }
        return Result.success();
    }


    /**
     * 获取店铺状态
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
        log.info("获取店铺状态：{}",status==1?"营业中":"打烊中");

        return Result.success(status);
    }




}
