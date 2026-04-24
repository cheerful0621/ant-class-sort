package com.ant.mapper;

import com.ant.antalgorithm.model.Class;
import com.ant.entity.Classes;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClassesMapper {

    @Select("select * from classes where major_id=#{majorId}")
    List<Class> getClasses(Long majorId);

    @Select("select id, class_name as className from classes where major_id=#{majorId}")
    List<Classes> getClassesByMajorId(Long majorId);
}
