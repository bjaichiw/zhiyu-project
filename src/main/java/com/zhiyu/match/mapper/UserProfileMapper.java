package com.zhiyu.match.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.match.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {

    /**
     * 推荐候选人：异性、资料完整度达标、排除自己/已心动/已拉黑
     */
    @Select("""
            SELECT p.* FROM t_user_profile p
            JOIN t_user u ON u.id = p.user_id AND u.status = 0 AND u.deleted = 0
            WHERE p.gender = #{targetGender}
              AND p.completeness >= 60
              AND p.user_id <> #{userId}
              AND NOT EXISTS (SELECT 1 FROM t_like_record l
                              WHERE l.from_user_id = #{userId} AND l.to_user_id = p.user_id)
              AND NOT EXISTS (SELECT 1 FROM t_block b
                              WHERE b.user_id = #{userId} AND b.blocked_user_id = p.user_id)
            ORDER BY p.completeness DESC, p.id DESC
            """)
    List<UserProfile> selectCandidates(@Param("userId") Long userId, @Param("targetGender") Integer targetGender);
}
