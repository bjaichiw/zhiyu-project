package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话表，始终保存 userAId < userBId
 */
@Data
@TableName("t_conversation")
public class Conversation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userAId;

    private Long userBId;

    private String lastMessage;

    private LocalDateTime lastTime;

    private LocalDateTime createdAt;

    public static Conversation of(Long me, Long other) {
        Conversation c = new Conversation();
        c.setUserAId(Math.min(me, other));
        c.setUserBId(Math.max(me, other));
        c.setCreatedAt(LocalDateTime.now());
        c.setLastTime(LocalDateTime.now());
        return c;
    }

    public Long otherUserId(Long me) {
        return userAId.equals(me) ? userBId : userAId;
    }
}
