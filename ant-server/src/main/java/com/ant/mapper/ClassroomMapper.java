package com.ant.mapper;

import com.ant.antalgorithm.model.ClassroomInfo;
import com.ant.dto.ClassroomAlterDto;
import com.ant.dto.ClassroomPageQueryDto;
import com.ant.entity.Classroom;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClassroomMapper {
    @Select("select * from classroom")
     List<ClassroomInfo> getClassrooms();

    /**
     * 新增教室
     * @param classroom
     */
    @Insert("insert into classroom( " +
            "classroom_name, capacity, classroom_type, " +
            "status, created_at, updated_at) " +
            "values (" +
            "#{classroomName}, #{capacity}, #{classroomType}," +
            "#{status}, #{createdAt}, #{updatedAt})")
    void insert(Classroom classroom);

    // 删除教室
    @Delete("delete from classroom where id = #{classroomId}")
    void delete(int classroomId);

    // 查询教室列表
    Page<Classroom> pageQuery(ClassroomPageQueryDto classroomPageQueryDto);

    // 根据教室id查询教室详情
    Classroom getClassroom(int classroomId);

    // 修改教室
    void update(ClassroomAlterDto classroom);

    // 获取教室数量
    @Select("select count(1) from classroom")
    Integer count();
}