package com.zhiyu.match.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.match.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 把会话中发给我的未读消息置为已读
     */
    @Update("""
            UPDATE t_message SET is_read = 1
            WHERE conversation_id = #{conversationId}
              AND from_user_id <> #{userId}
              AND is_read = 0
            """)
    int markRead(@Param("conversationId") Long conversationId, @Param("userId") Long userId);
}
