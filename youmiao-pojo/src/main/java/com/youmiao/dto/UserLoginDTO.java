package com.youmiao.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * C端用户登录
 * 宠物护理商城 Web 端：使用「手机号 + 验证码」登录（演示环境验证码固定为 123456）
 */
@Data
public class UserLoginDTO implements Serializable {

    private String phone; //手机号

    private String code;  //验证码

}
