package com.zhiyu.match.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 沟通模块出入参
 */
public class ChatDtos {

    public record ApplyRequest(
            @NotNull(message = "目标用户不能为空") Long toUserId,
            @NotBlank(message = "请填写打招呼内容")
            @Size(max = 100, message = "打招呼内容最长 100 字")
            String message) {
    }

    public record HandleRequest(
            @NotNull(message = "申请 ID 不能为空") Long applyId,
            @NotNull(message = "请选择同意或拒绝") Boolean agree) {
    }

    public record SendRequest(
            @NotNull(message = "会话 ID 不能为空") Long conversationId,
            @NotNull(message = "消息类型不能为空") Integer type,
            @NotBlank(message = "消息内容不能为空")
            @Size(max = 1000, message = "消息内容最长 1000 字")
            String content) {
    }

    public record BlockRequest(@NotNull(message = "目标用户不能为空") Long targetUserId) {
    }

    public record ConversationVO(Long conversationId,
                                 Long otherUserId,
                                 String otherNickname,
                                 String otherAvatar,
                                 String lastMessage,
                                 LocalDateTime lastTime,
                                 Long unreadCount) {
    }

    public record MessageVO(Long id,
                            Long conversationId,
                            Long fromUserId,
                            Integer type,
                            String content,
                            Integer isRead,
                            LocalDateTime createdAt) {
    }
}
