package com.ant.controller.admin;

import com.ant.dto.TeacherDTO;
import com.ant.dto.TeacherPageQueryDTO;
import com.ant.entity.Teacher;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.TeacherService;
import com.github.pagehelper.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/teacher")
@Slf4j
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @PostMapping("/add")
    public Result<String> add(@RequestBody TeacherDTO dto) {
        teacherService.add(dto);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult> page(TeacherPageQueryDTO dto) {
        log.info("分页查询老师信息：{}", dto);
        PageResult pageResult = teacherService.PageQuery(dto);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Teacher> getById(@PathVariable Long id) {
        Teacher teacher = teacherService.getById(id);
        return Result.success(teacher);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody TeacherDTO dto) {
        teacherService.update(dto);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    public Result<String> startOrStop(@PathVariable Integer status, Long id) {
        teacherService.startOrStop(status, id);
        return Result.success();
    }


    /**
     * 统计老师数量
     */
    @GetMapping("/count")
    public Result<Integer> count(){
        log.info("统计老师数量");
        Integer count = teacherService.count();
        return Result.success(count);
    }

}
