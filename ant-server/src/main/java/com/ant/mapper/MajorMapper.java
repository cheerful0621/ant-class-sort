package com.ant.mapper;

import com.ant.dto.MajorPageQueryDto;
import com.ant.entity.Major;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper // 持久层，对数据库进行操作
public interface MajorMapper {
    /**
     * 添加专业信息
     * @param major
     */
// ... existing code ...

    @Insert("insert into majors(major_name,major_code,college_id,study_duration,description,created_at,updated_at) values(#{majorName},#{majorCode},#{collegeId},#{studyDuration},#{description},#{createdAt},#{updatedAt})")
    void insert(Major major);

// ... existing code ...


    /**
     * 查询专业列表
     * @param majorPageQueryDto
     */
    Page<Major> pageQuery(MajorPageQueryDto majorPageQueryDto);

    /**
     * 根据collegeId查询专业列表
     * @param collegeId
     * @return
     */
    List<Major> getMajorByCollegeId(Long collegeId);

    /**
     * 根据id查询专业信息
     * @param id
     * @return
     */
    @Select("select * from majors where id = #{id}")
    Major getMajorByid(long id);

    /**
     * 修改专业信息
     * @param major
     */
    void update(Major major);

    /**
     * 删除专业信息
     * @param id
     */
    void deleteMajor(Long id);

    /**
     * 查询专业数量
     * @return
     */
    @Select("select count(1) from majors")
    Integer count();

    /**
     * 根据id查询专业名称
     * @param id
     * @return
     */
    @Select("select major_name from majors where id = #{id}")
    String getNameById(Long id);
}
