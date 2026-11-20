package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 拉黑表，(user_id, blocked_user_id) 唯一索引
 */
@Data
@TableName("t_block")
public class Block {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long blockedUserId;

    private LocalDateTime createdAt;
}
