package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天申请表
 */
@Data
@TableName("t_chat_apply")
public class ChatApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fromUserId;

    private Long toUserId;

    private String message;

    /** 0-待处理 1-同意 2-拒绝 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime handledAt;
}
