package com.youmiao.controller.user;

import com.youmiao.constant.StatusConstant;
import com.youmiao.entity.Dish;
import com.youmiao.result.Result;
import com.youmiao.service.DishService;
import com.youmiao.vo.DishVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Tag(name = "C端-商品/服务浏览接口")
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 查询起售中的商品/服务
     * categoryId 为空时返回全部起售中的商品/服务（用于首页精选、搜索等场景）
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "根据分类id查询商品/服务（不传分类返回全部）")
    public Result<List<DishVO>> list(Long categoryId) {
        String key = "dish_" + categoryId;

        // 仅按分类查询时使用 Redis 缓存
        if (categoryId != null) {
            try {
                List<DishVO> cached = (List<DishVO>) redisTemplate.opsForValue().get(key);
                if (cached != null) {
                    return Result.success(cached);
                }
            } catch (Exception e) {
                log.warn("读取商品缓存失败，直接查询数据库：{}", e.getMessage());
            }
        }
        log.info("从redis中未查询到商品数据，开始查询数据库，categoryId={}", categoryId);

        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);//查询起售中的商品/服务
        List<DishVO> list = dishService.listWithFlavor(dish);

        if (categoryId != null) {
            try {
                redisTemplate.opsForValue().set(key, list);
            } catch (Exception e) {
                log.warn("写入商品缓存失败：{}", e.getMessage());
            }
        }
        return Result.success(list);
    }

    /**
     * 根据id查询商品/服务详情（含规格）
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询商品/服务详情")
    public Result<DishVO> detail(@PathVariable Long id) {
        DishVO dishVO = dishService.getByIdWithFlavor(id);
        if (dishVO == null) {
            return Result.error("商品不存在或已下架");
        }
        return Result.success(dishVO);
    }
}
