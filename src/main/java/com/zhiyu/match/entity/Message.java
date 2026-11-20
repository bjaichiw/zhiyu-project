package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息表
 */
@Data
@TableName("t_message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long conversationId;

    private Long fromUserId;

    /** 1-文字 2-图片 */
    private Integer type;

    private String content;

    /** 0-未读 1-已读 */
    private Integer isRead;

    private LocalDateTime createdAt;
}
