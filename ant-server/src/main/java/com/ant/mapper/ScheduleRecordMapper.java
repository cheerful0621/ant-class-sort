package com.ant.mapper;

import com.ant.dto.SortClassPageQueryDTO;
import com.ant.entity.ScheduleRecord;
import com.ant.vo.ScheduleRecordVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ScheduleRecordMapper {
    @Insert("insert into schedule_record(name,class_time,college_id,college_name,major_id,major_name,created_id) values(#{name},#{classTime},#{collegeId},#{collegeName},#{majorId},#{majorName},#{createdId})")
    @Options(useGeneratedKeys = true, keyColumn = "id", keyProperty = "id")
    void insert(ScheduleRecord scheduleRecord);

    @Delete("delete from schedule_record where id=#{id}")
    void delete(Long id);


    Page<ScheduleRecordVO> pageQuery(SortClassPageQueryDTO queryDTO);
}
