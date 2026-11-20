package com.zhiyu.match.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhiyu.match.common.BusinessException;
import com.zhiyu.match.common.ResultCode;
import com.zhiyu.match.dto.ProfileDtos.MateConditionRequest;
import com.zhiyu.match.dto.ProfileDtos.ProfileRequest;
import com.zhiyu.match.dto.ProfileDtos.VerifyRequest;
import com.zhiyu.match.vo.MateConditionVO;
import com.zhiyu.match.vo.ProfileVO;
import com.zhiyu.match.vo.UserCardVO;
import com.zhiyu.match.entity.Block;
import com.zhiyu.match.entity.MateCondition;
import com.zhiyu.match.entity.User;
import com.zhiyu.match.entity.UserPhoto;
import com.zhiyu.match.entity.UserProfile;
import com.zhiyu.match.entity.UserVerify;
import com.zhiyu.match.mapper.BlockMapper;
import com.zhiyu.match.mapper.MateConditionMapper;
import com.zhiyu.match.mapper.UserMapper;
import com.zhiyu.match.mapper.UserPhotoMapper;
import com.zhiyu.match.mapper.UserProfileMapper;
import com.zhiyu.match.mapper.UserVerifyMapper;
import com.zhiyu.match.security.AesCipher;
import com.zhiyu.match.service.ProfileService;
import com.zhiyu.match.support.UserCardAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private static final int MAX_PHOTOS = 9;

    private final UserProfileMapper profileMapper;
    private final MateConditionMapper conditionMapper;
    private final UserPhotoMapper photoMapper;
    private final UserVerifyMapper verifyMapper;
    private final UserMapper userMapper;
    private final BlockMapper blockMapper;
    private final AesCipher aesCipher;
    private final UserCardAssembler assembler;

    @Override
    public ProfileVO myProfile(Long userId) {
        UserProfile profile = findByUserId(userId);
        List<String> photos = photoMapper.selectList(Wrappers.<UserPhoto>lambdaQuery()
                        .eq(UserPhoto::getUserId, userId)
                        .orderByDesc(UserPhoto::getIsMain)
                        .orderByAsc(UserPhoto::getId))
                .stream().map(UserPhoto::getUrl).toList();

        MateCondition condition = conditionMapper.selectOne(Wrappers.<MateCondition>lambdaQuery()
                .eq(MateCondition::getUserId, userId).last("limit 1"));

        MateConditionVO conditionVO = condition == null ? null : new MateConditionVO(
                condition.getAgeMin(), condition.getAgeMax(), condition.getHeightMin(),
                condition.getHeightMax(), condition.getEducation(), condition.getCity(),
                condition.getMaritalStatus());

        return new ProfileVO(toCard(userId, profile), conditionVO, photos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProfile(Long userId, ProfileRequest request) {
        int age = Period.between(request.birthday(), LocalDate.now()).getYears();
        if (age < 18 || age > 100) {
            throw new BusinessException("年龄需在 18-100 岁之间");
        }

        UserProfile profile = findByUserId(userId);
        boolean insert = profile == null;
        if (insert) {
            profile = new UserProfile();
            profile.setUserId(userId);
            profile.setCreatedAt(LocalDateTime.now());
        }
        profile.setNickname(request.nickname());
        profile.setGender(request.gender());
        profile.setBirthday(request.birthday());
        profile.setHeight(request.height());
        profile.setEducation(request.education());
        profile.setOccupation(request.occupation());
        profile.setIncome(request.income());
        profile.setCity(request.city());
        profile.setMaritalStatus(request.maritalStatus());
        profile.setIntro(request.intro());
        profile.setAvatar(request.avatar());
        profile.setCompleteness(calcCompleteness(profile));
        profile.setUpdatedAt(LocalDateTime.now());

        if (insert) {
            profileMapper.insert(profile);
        } else {
            profileMapper.updateById(profile);
        }
    }

    @Override
    public void saveCondition(Long userId, MateConditionRequest request) {
        if (request.ageMin() > request.ageMax()) {
            throw new BusinessException("年龄区间不合法");
        }
        if (request.heightMin() != null && request.heightMax() != null
                && request.heightMin() > request.heightMax()) {
            throw new BusinessException("身高区间不合法");
        }
        MateCondition condition = conditionMapper.selectOne(Wrappers.<MateCondition>lambdaQuery()
                .eq(MateCondition::getUserId, userId).last("limit 1"));
        boolean insert = condition == null;
        if (insert) {
            condition = new MateCondition();
            condition.setUserId(userId);
        }
        condition.setAgeMin(request.ageMin());
        condition.setAgeMax(request.ageMax());
        condition.setHeightMin(request.heightMin());
        condition.setHeightMax(request.heightMax());
        condition.setEducation(request.education());
        condition.setCity(request.city());
        condition.setMaritalStatus(request.maritalStatus());
        if (insert) {
            conditionMapper.insert(condition);
        } else {
            conditionMapper.updateById(condition);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitVerify(Long userId, VerifyRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (Objects.equals(user.getVerifyStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "认证材料正在审核中，请勿重复提交");
        }
        if (Objects.equals(user.getVerifyStatus(), 2)) {
            throw new BusinessException(ResultCode.CONFLICT, "您已完成实名认证");
        }
        if (!request.idCard().matches("(^\\d{15}$)|(^\\d{17}([0-9]|X|x)$)")) {
            throw new BusinessException("身份证号格式不正确");
        }

        UserVerify verify = new UserVerify();
        verify.setUserId(userId);
        verify.setRealName(request.realName());
        verify.setIdCard(aesCipher.encrypt(request.idCard()));
        verify.setPhotoUrl(request.photoUrl());
        verify.setStatus(0);
        verify.setCreatedAt(LocalDateTime.now());
        verifyMapper.insert(verify);

        user.setVerifyStatus(1);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public void addPhoto(Long userId, String url) {
        Long count = photoMapper.selectCount(Wrappers.<UserPhoto>lambdaQuery()
                .eq(UserPhoto::getUserId, userId));
        if (count != null && count >= MAX_PHOTOS) {
            throw new BusinessException("相册最多上传 " + MAX_PHOTOS + " 张照片");
        }
        UserPhoto photo = new UserPhoto();
        photo.setUserId(userId);
        photo.setUrl(url);
        photo.setIsMain(count != null && count == 0 ? 1 : 0);
        photo.setAuditStatus(1);
        photo.setCreatedAt(LocalDateTime.now());
        photoMapper.insert(photo);
    }

    @Override
    public void deletePhoto(Long userId, Long photoId) {
        UserPhoto photo = photoMapper.selectById(photoId);
        if (photo == null || !Objects.equals(photo.getUserId(), userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "照片不存在或无权操作");
        }
        photoMapper.deleteById(photoId);
    }

    @Override
    public UserCardVO card(Long currentUserId, Long targetUserId) {
        if (Objects.equals(currentUserId, targetUserId)) {
            return toCard(targetUserId, findByUserId(targetUserId));
        }
        User target = userMapper.selectById(targetUserId);
        if (target == null || (target.getStatus() != null && target.getStatus() == 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        Long blocked = blockMapper.selectCount(Wrappers.<Block>lambdaQuery()
                .and(w -> w.eq(Block::getUserId, currentUserId).eq(Block::getBlockedUserId, targetUserId))
                .or(w -> w.eq(Block::getUserId, targetUserId).eq(Block::getBlockedUserId, currentUserId)));
        if (blocked != null && blocked > 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无法查看该用户资料");
        }
        UserProfile profile = findByUserId(targetUserId);
        if (profile == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该用户尚未完善资料");
        }
        return toCard(targetUserId, profile);
    }

    private UserProfile findByUserId(Long userId) {
        return profileMapper.selectOne(Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId).last("limit 1"));
    }

    private UserCardVO toCard(Long userId, UserProfile p) {
        if (p == null) {
            return null;
        }
        User user = userMapper.selectById(userId);
        boolean verified = user != null && Objects.equals(user.getVerifyStatus(), 2);
        int age = p.getBirthday() == null ? 0 : Period.between(p.getBirthday(), LocalDate.now()).getYears();
        return new UserCardVO(userId, p.getNickname(), p.getGender(), age, p.getHeight(),
                p.getEducation(), p.getOccupation(), p.getIncome(), p.getCity(),
                p.getMaritalStatus(), p.getIntro(), p.getAvatar(),
                p.getCompleteness(), verified);
    }

    private int calcCompleteness(UserProfile p) {
        int score = 0;
        score += isBlank(p.getNickname()) ? 0 : 10;
        score += p.getGender() == null ? 0 : 10;
        score += p.getBirthday() == null ? 0 : 10;
        score += p.getHeight() == null ? 0 : 10;
        score += isBlank(p.getEducation()) ? 0 : 10;
        score += isBlank(p.getOccupation()) ? 0 : 10;
        score += isBlank(p.getIncome()) ? 0 : 5;
        score += isBlank(p.getCity()) ? 0 : 10;
        score += p.getMaritalStatus() == null ? 0 : 5;
        score += isBlank(p.getIntro()) ? 0 : 10;
        score += isBlank(p.getAvatar()) ? 0 : 10;
        return score;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
