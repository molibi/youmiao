package com.youmiao.controller.user;


import com.youmiao.constant.JwtClaimsConstant;
import com.youmiao.context.BaseContext;
import com.youmiao.dto.UserLoginDTO;
import com.youmiao.entity.User;
import com.youmiao.properties.JwtProperties;
import com.youmiao.result.Result;
import com.youmiao.service.UserService;
import com.youmiao.utils.JwtUtil;
import com.youmiao.vo.UserLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Tag(name = "用户相关接口")
@Slf4j
public class UserController {


    @Autowired
    private UserService userService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 用户登录（手机号 + 验证码，演示验证码 123456）
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录，phone：{}", userLoginDTO.getPhone());

        User user = userService.login(userLoginDTO);

        //为用户生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());

        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(token)
                .build();
        return Result.success(userLoginVO);
    }

    /**
     * 查询当前登录用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "查询当前登录用户信息")
    public Result<User> info() {
        User user = userService.getById(BaseContext.getCurrentId());
        // 不向前端暴露 openid
        user.setOpenid(null);
        return Result.success(user);
    }

    /**
     * 修改当前登录用户资料（昵称、性别、头像）
     */
    @PutMapping("/info")
    @Operation(summary = "修改当前登录用户资料")
    public Result updateInfo(@RequestBody User user) {
        user.setId(BaseContext.getCurrentId());
        user.setPhone(null);
        userService.update(user);
        return Result.success();
    }
}
