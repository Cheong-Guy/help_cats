package com.catcare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catcare.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
