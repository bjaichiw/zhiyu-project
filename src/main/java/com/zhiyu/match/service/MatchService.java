package com.zhiyu.match.service;

import com.zhiyu.match.common.PageResult;
import com.zhiyu.match.dto.MatchDtos.LikeVO;
import com.zhiyu.match.dto.MatchDtos.RecommendQuery;
import com.zhiyu.match.dto.ProfileDtos.UserCardVO;

import java.util.List;

public interface MatchService {

    PageResult<UserCardVO> recommend(Long userId, RecommendQuery query);

    LikeVO like(Long userId, Long targetUserId);

    List<UserCardVO> myMatches(Long userId);
}
