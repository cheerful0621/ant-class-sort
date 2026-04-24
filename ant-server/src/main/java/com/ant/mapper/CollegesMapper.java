package com.ant.mapper;

import com.ant.entity.Colleges;
import com.ant.vo.CollegesVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CollegesMapper {

    @Insert("insert into colleges(college_name, dean, description,created_at,updated_at) values(#{collegeName}, #{dean}, #{description}, #{createdAt}, #{updatedAt})")
    void add(Colleges colleges);

    Page<Colleges> pageQuery(String name);

    @Select("select * from colleges where id = #{id}")
    Colleges getById(Long id);

    @Delete("delete from colleges where id = #{id}")
    void delete(Long id);

    @Select("select count(*) from colleges")
    int count();

    @Select("select college_name from colleges where id = #{id}")
    String getNameById(Long id);
}

