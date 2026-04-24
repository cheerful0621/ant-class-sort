package com.ant.controller.user;

import com.ant.dto.ClassroomPageQueryDto;
import com.ant.dto.CourseDto;
import com.ant.entity.Classroom;
import com.ant.entity.CourseSchedule;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.ClassroomService;
import com.ant.service.CourseService;
import com.ant.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/user")
@Api(tags = "用户-课程接口")
@Slf4j
public class CourseController {
    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;


    // ... existing code ...

    @GetMapping("/login")
    @ApiOperation("用户登录")
    public Result<String> login(String username, String password, HttpServletResponse response) {
        return userService.login(username, password, response);
    }

// ... existing code ...

    /**
     * 查询个人课表
     */
    @GetMapping("/course/timetable")
    @ApiOperation("查询个人课表")
    public Result<List<CourseSchedule>> getClassroom() {
        return courseService.getCourse();
    }


}
