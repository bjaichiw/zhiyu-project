package com.zhiyu.match.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyu.match.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
