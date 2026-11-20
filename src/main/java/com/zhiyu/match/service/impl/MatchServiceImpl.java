package com.zhiyu.match.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhiyu.match.common.BusinessException;
import com.zhiyu.match.common.PageResult;
import com.zhiyu.match.common.ResultCode;
import com.zhiyu.match.dto.MatchDtos.LikeVO;
import com.zhiyu.match.dto.MatchDtos.RecommendQuery;
import com.zhiyu.match.dto.ProfileDtos.UserCardVO;
import com.zhiyu.match.entity.Block;
import com.zhiyu.match.entity.LikeRecord;
import com.zhiyu.match.entity.MatchRecord;
import com.zhiyu.match.entity.User;
import com.zhiyu.match.entity.UserProfile;
import com.zhiyu.match.mapper.BlockMapper;
import com.zhiyu.match.mapper.LikeRecordMapper;
import com.zhiyu.match.mapper.MatchRecordMapper;
import com.zhiyu.match.mapper.UserMapper;
import com.zhiyu.match.mapper.UserProfileMapper;
import com.zhiyu.match.service.MatchService;
import com.zhiyu.match.support.UserCardAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final UserProfileMapper profileMapper;
    private final LikeRecordMapper likeMapper;
    private final MatchRecordMapper matchMapper;
    private final BlockMapper blockMapper;
    private final UserMapper userMapper;
    private final UserCardAssembler assembler;

    @Value("${zhiyu.like.daily-limit:20}")
    private int dailyLikeLimit;

    /** 单机每日心动配额，生产环境应放 Redis */
    private final Map<Long, Quota> quotas = new ConcurrentHashMap<>();

    private record Quota(LocalDate date, AtomicInteger used) {
    }

    @Override
    public PageResult<UserCardVO> recommend(Long userId, RecommendQuery query) {
        UserProfile me = findByUserId(userId);
        if (me == null || me.getGender() == null) {
            throw new BusinessException("请先完善个人资料后再查看推荐");
        }
        int targetGender = me.getGender() == 1 ? 2 : 1;

        List<UserProfile> candidates = profileMapper.selectCandidates(userId, targetGender).stream()
                .filter(p -> matchQuery(p, query))
                .toList();

        long total = candidates.size();
        long current = query.current();
        long size = query.limit();
        int from = (int) Math.min((current - 1) * size, total);
        int to = (int) Math.min(from + size, total);

        return PageResult.of(total, current, size, assembler.toCards(candidates.subList(from, to)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LikeVO like(Long userId, Long targetUserId) {
        if (Objects.equals(userId, targetUserId)) {
            throw new BusinessException("不能对自己心动");
        }
        User target = userMapper.selectById(targetUserId);
        if (target == null || Objects.equals(target.getStatus(), 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        ensureNotBlocked(userId, targetUserId);

        Long liked = likeMapper.selectCount(Wrappers.<LikeRecord>lambdaQuery()
                .eq(LikeRecord::getFromUserId, userId)
                .eq(LikeRecord::getToUserId, targetUserId));
        if (liked != null && liked > 0) {
            return new LikeVO(true, isMatched(userId, targetUserId), targetUserId, "已经心动过了");
        }

        consumeQuota(userId);

        LikeRecord record = new LikeRecord();
        record.setFromUserId(userId);
        record.setToUserId(targetUserId);
        record.setCreatedAt(LocalDateTime.now());
        try {
            likeMapper.insert(record);
        } catch (DuplicateKeyException e) {
            return new LikeVO(true, isMatched(userId, targetUserId), targetUserId, "已经心动过了");
        }

        Long reverse = likeMapper.selectCount(Wrappers.<LikeRecord>lambdaQuery()
                .eq(LikeRecord::getFromUserId, targetUserId)
                .eq(LikeRecord::getToUserId, userId));
        if (reverse != null && reverse > 0) {
            boolean created = createMatch(userId, targetUserId);
            return new LikeVO(true, true, targetUserId,
                    created ? "你们互相心动了，快去打个招呼吧" : "你们已经匹配成功");
        }
        return new LikeVO(true, false, null, "心动成功，等待对方回应");
    }

    @Override
    public List<UserCardVO> myMatches(Long userId) {
        List<Long> otherIds = matchMapper.selectList(Wrappers.<MatchRecord>lambdaQuery()
                        .and(w -> w.eq(MatchRecord::getUserAId, userId).or().eq(MatchRecord::getUserBId, userId)))
                .stream()
                .map(m -> Objects.equals(m.getUserAId(), userId) ? m.getUserBId() : m.getUserAId())
                .toList();
        if (otherIds.isEmpty()) {
            return List.of();
        }
        return assembler.toCards(profileMapper.selectList(Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, otherIds)));
    }

    private boolean matchQuery(UserProfile p, RecommendQuery q) {
        int age = p.getBirthday() == null ? 0 : Period.between(p.getBirthday(), LocalDate.now()).getYears();
        if (q.ageMin() != null && age < q.ageMin()) {
            return false;
        }
        if (q.ageMax() != null && age > q.ageMax()) {
            return false;
        }
        if (q.heightMin() != null && (p.getHeight() == null || p.getHeight() < q.heightMin())) {
            return false;
        }
        if (q.heightMax() != null && (p.getHeight() == null || p.getHeight() > q.heightMax())) {
            return false;
        }
        if (q.education() != null && !q.education().isBlank()
                && !q.education().equals(p.getEducation())) {
            return false;
        }
        if (q.city() != null && !q.city().isBlank() && !q.city().equals(p.getCity())) {
            return false;
        }
        if (q.maritalStatus() != null && !q.maritalStatus().equals(p.getMaritalStatus())) {
            return false;
        }
        return true;
    }

    private boolean isMatched(Long userId, Long targetUserId) {
        Long count = matchMapper.selectCount(Wrappers.<MatchRecord>lambdaQuery()
                .eq(MatchRecord::getUserAId, Math.min(userId, targetUserId))
                .eq(MatchRecord::getUserBId, Math.max(userId, targetUserId)));
        return count != null && count > 0;
    }

    private boolean createMatch(Long userId, Long targetUserId) {
        try {
            matchMapper.insert(MatchRecord.of(userId, targetUserId));
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    private void consumeQuota(Long userId) {
        LocalDate today = LocalDate.now();
        Quota quota = quotas.compute(userId, (k, old) ->
                (old == null || !old.date().equals(today)) ? new Quota(today, new AtomicInteger(0)) : old);
        int used = quota.used().incrementAndGet();
        if (used > dailyLikeLimit) {
            quota.used().decrementAndGet();
            throw new BusinessException(ResultCode.FORBIDDEN,
                    "今日心动次数已用完（每日 " + dailyLikeLimit + " 次），开通会员可提升上限");
        }
    }

    private void ensureNotBlocked(Long userId, Long targetUserId) {
        Long count = blockMapper.selectCount(Wrappers.<Block>lambdaQuery()
                .and(w -> w.eq(Block::getUserId, userId).eq(Block::getBlockedUserId, targetUserId))
                .or(w -> w.eq(Block::getUserId, targetUserId).eq(Block::getBlockedUserId, userId)));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无法对该用户操作");
        }
    }

    private UserProfile findByUserId(Long userId) {
        return profileMapper.selectOne(Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId).last("limit 1"));
    }
}
