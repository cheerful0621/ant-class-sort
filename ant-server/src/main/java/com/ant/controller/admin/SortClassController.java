package com.ant.controller.admin;


import com.ant.dto.AdminTimetableDTO;
import com.ant.dto.SortClassDTO;
import com.ant.dto.SortClassPageQueryDTO;
import com.ant.entity.Classes;
import com.ant.entity.CourseSchedule;
import com.ant.mapper.ClassesMapper;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.SortClassService;

import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/sortclass")
@Api(tags = "班级排序接口")
public class SortClassController {

    @Autowired
    private SortClassService sortClassService;

    @Autowired
    private ClassesMapper classesMapper;

    @PostMapping("/sort")
    public Result<String> sort(@RequestBody SortClassDTO sortClassDTO){
        sortClassService.sort(sortClassDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id){
        sortClassService.delete(id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult> page(
            @RequestParam(value = "college_id", required = false) Long collegeId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(value = "page_size", required = false) Integer pageSize){
        SortClassPageQueryDTO queryDTO = new SortClassPageQueryDTO(collegeId, page, pageSize);
        PageResult pageResult = sortClassService.page(queryDTO);
        return Result.success(pageResult);
    }

        @GetMapping("/timetable")
    public Result<List<CourseSchedule>> timetable(
            @RequestParam(value = "schedule_record_id", required = false) Long scheduleRecordId,
            @RequestParam(value = "class_id", required = false) Long classId){
        AdminTimetableDTO adminTimetableDTO = new AdminTimetableDTO(scheduleRecordId, classId);
        log.info("排课信息：{}", adminTimetableDTO);
        return sortClassService.timetable(adminTimetableDTO);

    }

    @GetMapping("/classes")
    public Result<List<Classes>> getClassesByMajor(@RequestParam Long majorId){
        return Result.success(classesMapper.getClassesByMajorId(majorId));
    }




}
