package com.zhiyu.match.support;

import com.zhiyu.match.dto.ProfileDtos.UserCardVO;
import com.zhiyu.match.entity.User;
import com.zhiyu.match.entity.UserProfile;
import com.zhiyu.match.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 资料 -> 对外展示卡片，统一脱敏口径（不返回手机号、身份证等敏感信息）
 */
@Component
@RequiredArgsConstructor
public class UserCardAssembler {

    private final UserMapper userMapper;

    public UserCardVO toCard(UserProfile p) {
        if (p == null) {
            return null;
        }
        return toCards(List.of(p)).get(0);
    }

    public List<UserCardVO> toCards(List<UserProfile> profiles) {
        if (profiles == null || profiles.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = profiles.stream().map(UserProfile::getUserId).toList();
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return profiles.stream().map(p -> {
            User user = userMap.get(p.getUserId());
            boolean verified = user != null && Objects.equals(user.getVerifyStatus(), 2);
            int age = p.getBirthday() == null ? 0 : Period.between(p.getBirthday(), LocalDate.now()).getYears();
            return new UserCardVO(p.getUserId(), p.getNickname(), p.getGender(), age, p.getHeight(),
                    p.getEducation(), p.getOccupation(), p.getIncome(), p.getCity(),
                    p.getMaritalStatus(), p.getIntro(), p.getAvatar(), p.getCompleteness(), verified);
        }).toList();
    }
}
