package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 匹配成功记录表，始终保存 userAId < userBId
 */
@Data
@TableName("t_match_record")
public class MatchRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userAId;

    private Long userBId;

    private LocalDateTime createdAt;

    public static MatchRecord of(Long me, Long other) {
        MatchRecord record = new MatchRecord();
        record.setUserAId(Math.min(me, other));
        record.setUserBId(Math.max(me, other));
        record.setCreatedAt(LocalDateTime.now());
        return record;
    }
}
