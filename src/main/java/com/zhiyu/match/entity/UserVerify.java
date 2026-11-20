package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实名认证记录表
 */
@Data
@TableName("t_user_verify")
public class UserVerify {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String realName;

    /** 身份证号（AES 加密存储） */
    private String idCard;

    private String photoUrl;

    /** 0-待审核 1-通过 2-驳回 */
    private Integer status;

    private String rejectReason;

    private Long auditorId;

    private LocalDateTime auditedAt;

    private LocalDateTime createdAt;
}
