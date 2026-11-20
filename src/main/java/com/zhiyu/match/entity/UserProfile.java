package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户资料表
 */
@Data
@TableName("t_user_profile")
public class UserProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String nickname;

    /** 1-男 2-女 */
    private Integer gender;

    private LocalDate birthday;

    /** 身高 cm */
    private Integer height;

    private String education;

    private String occupation;

    /** 收入区间，如 10-20w */
    private String income;

    private String city;

    /** 1-未婚 2-离异 3-丧偶 */
    private Integer maritalStatus;

    private String intro;

    private String avatar;

    /** 资料完整度 0-100 */
    private Integer completeness;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
