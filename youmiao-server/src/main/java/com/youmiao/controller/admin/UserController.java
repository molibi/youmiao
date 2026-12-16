package com.youmiao.controller.admin;

import com.youmiao.dto.UserPageQueryDTO;
import com.youmiao.entity.User;
import com.youmiao.result.PageResult;
import com.youmiao.result.Result;
import com.youmiao.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端-用户管理
 */
@RestController("adminUserController")
@RequestMapping("/admin/user")
@Slf4j
@Tag(name = "用户管理接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户分页查询
     */
    @GetMapping("/page")
    @Operation(summary = "用户分页查询")
    public Result<PageResult> page(UserPageQueryDTO userPageQueryDTO) {
        log.info("用户分页查询：{}", userPageQueryDTO);
        return Result.success(userService.pageQuery(userPageQueryDTO));
    }

    /**
     * 启用/禁用用户账号
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "启用禁用用户账号")
    public Result startOrStop(@PathVariable Integer status, Long id) {
        log.info("启用禁用用户账号：{}，{}", status, id);
        userService.startOrStop(status, id);
        return Result.success();
    }

    /**
     * 根据id查询用户
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询用户")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        user.setOpenid(null);
        return Result.success(user);
    }
}
