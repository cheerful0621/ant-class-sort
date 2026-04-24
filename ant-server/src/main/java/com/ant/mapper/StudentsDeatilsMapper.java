package com.ant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StudentsDeatilsMapper {
    @Select("SELECT class_id FROM students_details WHERE user_id = #{userId}")
    public Long getClassId(Long userId);
}
