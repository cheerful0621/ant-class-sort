package com.ant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("select password from users where username = #{username}")
    String getPasswordByUsername(String username);
    @Select("select id from users where username = #{username}")
    Long getUserIdByUsername(String username);
    @Select("select user_type as type from users where username = #{username}")
    Integer getUserTypeByUsername(String username);
}
