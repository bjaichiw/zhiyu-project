package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账号表
 */
@Data
@TableName("t_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String phone;

    /** 密码（BCrypt 哈希） */
    private String password;

    /** 0-正常 1-封禁 */
    private Integer status;

    /** 0-未认证 1-审核中 2-已认证 3-驳回 */
    private Integer verifyStatus;

    /** USER / ADMIN */
    private String role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
