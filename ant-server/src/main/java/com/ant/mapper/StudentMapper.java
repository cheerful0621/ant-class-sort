package com.ant.mapper;

import com.ant.entity.Major;
import com.ant.entity.Student;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StudentMapper {
    /*
     *新增学生
     * @pram student
     */
    @Insert("insert into students_details( " +
            "user_id,student_no,name," +
            "gender,college_id,major_id,class_id," +
            "phone,email,status,created_at,updated_at) " +
            "values (" +
            "#{user_id},#{student_no},#{name},#{gender},#{college_id}," +
            "#{major_id},#{class_id},#{phone},#{email},#{status}," +
            "#{created_at},#{updated_at})")
    void insert(Student student);
    /*
     *修改学生
     * @param student
     * @return
     */
    @Select("SELECT * FROM students_details WHERE user_id = #{user_id}")
    Student getById(Integer userId);
    /**
     * 删除学生信息
     * @param id
     */
    void deleteByUserId(Integer id);

    void update(Student student);

}
