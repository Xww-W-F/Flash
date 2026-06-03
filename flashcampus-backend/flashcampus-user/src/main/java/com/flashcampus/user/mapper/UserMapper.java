package com.flashcampus.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flashcampus.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
