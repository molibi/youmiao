package com.youmiao.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 管理端-用户分页查询
 */
@Data
public class UserPageQueryDTO implements Serializable {

    private int page = 1;

    private int pageSize = 10;

    private String name;

    private String phone;

    private Integer status;

}
