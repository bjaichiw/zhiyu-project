package com.zhiyu.match.service;

import com.zhiyu.match.dto.ProfileDtos.MateConditionRequest;
import com.zhiyu.match.dto.ProfileDtos.ProfileRequest;
import com.zhiyu.match.dto.ProfileDtos.ProfileVO;
import com.zhiyu.match.dto.ProfileDtos.UserCardVO;
import com.zhiyu.match.dto.ProfileDtos.VerifyRequest;

public interface ProfileService {

    ProfileVO myProfile(Long userId);

    void saveProfile(Long userId, ProfileRequest request);

    void saveCondition(Long userId, MateConditionRequest request);

    void submitVerify(Long userId, VerifyRequest request);

    void addPhoto(Long userId, String url);

    void deletePhoto(Long userId, Long photoId);

    UserCardVO card(Long currentUserId, Long targetUserId);
}
