package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 相册表
 */
@Data
@TableName("t_user_photo")
public class UserPhoto {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String url;

    /** 0-否 1-是 */
    private Integer isMain;

    /** 0-待审核 1-通过 2-驳回 */
    private Integer auditStatus;

    private LocalDateTime createdAt;
}
