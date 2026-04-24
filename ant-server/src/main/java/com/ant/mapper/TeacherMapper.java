package com.ant.mapper;

import com.ant.dto.TeacherPageQueryDTO;
import com.ant.entity.Teacher;
import com.github.pagehelper.Page;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.*;

@Mapper
public interface TeacherMapper {

    @Insert("insert into teachers_details(user_id,name,gender,college_id,major_id,title,phone,email,is_instructor,status) values(#{userId},#{name},#{gender},#{collegeId},#{majorId},#{title},#{phone},#{email},#{isInstructor},#{status})")
    void add(Teacher teacher);

    Page<Teacher> PageQuery(TeacherPageQueryDTO dto);

    @Select("select * from teachers_details where id = #{id}")
    Teacher getById(Long id);

    @Select("select * from teachers_details where user_id = #{user_id}")
    Teacher getByUserId(Long user_id);

    @Delete("delete from teachers_details where id = #{id}")
    void delete(Long id);

    void update(Teacher teacher);

    @Update("update teachers_details set status = #{status} where id = #{id}")
    void startOrStop(Integer status, Long id);

    /**
     * 通过teachers_details表中的user_id找到users表中需要更改的值的位置(状态)
     * @param status
     * @param id
     */
    @Update("update users set status = #{status} where id = (select user_id from teachers_details where user_id = #{userId})")
    void updateUserStatusByTeacherId(Integer status, Integer id);

    @Select("select count(*) from teachers_details")
    Integer count();
}
