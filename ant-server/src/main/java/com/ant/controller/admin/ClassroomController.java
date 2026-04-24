package com.ant.controller.admin;

import com.ant.dto.ClassroomAlterDto;
import com.ant.dto.ClassroomDto;
import com.ant.dto.ClassroomPageQueryDto;
import com.ant.entity.Classroom;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.ClassroomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/classroom")
@Api(tags = "管理员-教室接口")
@Slf4j
public class ClassroomController {

    @Autowired
    private ClassroomService classroomService;

    /**
     * 添加教室信息
     * @param classroom
     * @return
     */
    @PostMapping("/add")
    @ApiOperation("添加教室信息")
    public Result addClassroom(@RequestBody ClassroomDto classroom) {
        log.info("添加教室信息: {}", classroom);
        classroomService.addClassroom(classroom);
        return Result.success();
    }

    /**
     * 删除教室信息（建议改为DELETE方法）
     */
    @PostMapping("/delete")
    @ApiOperation("删除教室信息")
    public Result deleteClassroom(@RequestBody Map<String, Object>  params) {
        Integer id = ((Number) params.get("id")).intValue();
        log.info("删除教室信息: {}", id);
        classroomService.deleteClassroom(id);
        return Result.success();
    }

    /**
     * 查询教室列表
     */
    @GetMapping("/page")
    @ApiOperation("查询教室列表")
    public Result<PageResult> getClassroomPage(ClassroomPageQueryDto classroomPageQueryDto) {
        log.info("查询教室列表: {}", classroomPageQueryDto);
        PageResult pageResult = classroomService.getClassroomList(classroomPageQueryDto);
        return Result.success(pageResult);
    }

    /**
     * 通过id查询教室详情
     */
    @GetMapping("/{id}")
    @ApiOperation("通过id查询教室详情")
    public Result<Classroom> getClassroom(@PathVariable int id) {
        log.info("查询教室详情，ID: {}", id);
        Classroom classroom = classroomService.getClassroom(id);
        return Result.success(classroom);
    }

    /**
     * 修改教室信息
     */
    @PutMapping("/update")  // 添加斜杠
    @ApiOperation("修改教室信息")
    public Result updateClassroom(@RequestBody ClassroomAlterDto classroom) {
        log.info("修改教室信息: {}", classroom);
        classroomService.updateClassroom(classroom);
        return Result.success();
    }

    /**
     * 统计教室数量
     */
    @GetMapping("/count")
    @ApiOperation("统计教室数量")
    public Result<Integer> count() {
        log.info("统计教室数量");
        Integer count = classroomService.count();
        return Result.success(count);
    }
}