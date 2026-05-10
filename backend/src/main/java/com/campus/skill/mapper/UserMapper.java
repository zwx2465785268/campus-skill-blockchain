package com.campus.skill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.skill.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
