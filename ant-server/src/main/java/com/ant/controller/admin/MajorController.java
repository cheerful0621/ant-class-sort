package com.ant.controller.admin;

import com.ant.dto.MajorDeleteDto;
import com.ant.dto.MajorDto;
import com.ant.dto.MajorPageQueryDto;
import com.ant.entity.Major;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.CollegesService;
import com.ant.service.MajorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // 拿到前端给我们的请求参数
@RequestMapping("/admin/major")
@Api(tags = "管理员-专业接口")
@Slf4j // log 日志
public class MajorController {
    @Autowired
    private MajorService majorService;
    @Autowired
    private CollegesService collegesService;

    /**
     * 添加专业信息
     * @param majorDto
     * @return
     */
    @PostMapping("/add")
    @ApiOperation("添加专业信息")
    public Result addMajor(@RequestBody MajorDto majorDto){
        log.info("添加专业信息：{}",majorDto);
        majorService.addMajor(majorDto);
        return Result.success();
    }

    // get 一般来说形参不用加注解

    // post  一般来说形参需要加注解 加上@RequestBody

    // put  一般来说形参需要加注解 加上@RequestBody


    /**
     * 查询专业列表
      * @param majorPageQueryDto
     * @return
    @GetMapping("/page")
    @ApiOperation("查询专业列表")
    public Result<PageResult> getMajorList(MajorPageQueryDto majorPageQueryDto){
        log.info("查询专业列表：{}",majorPageQueryDto);
        PageResult pageResult = majorService.getMajorList(majorPageQueryDto);
        return Result.success(pageResult);
    }*/

    /**
     * 分页查询专业
     * @param majorPageQueryDto
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("分页查询专业")
    public Result<PageResult> getMajorList(MajorPageQueryDto majorPageQueryDto){
        log.info("分页查询专业：{}",majorPageQueryDto);
        PageResult pageResult = majorService.getMajorList(majorPageQueryDto);
        return Result.success(pageResult);
    }



    /**
     * 根据学院id查询专业列表
     * @param college_id
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据学院id查询专业列表")
    public Result<List<Major>> getMajorByCollegid(@RequestParam Long college_id){
        log.info("根据学院id查询专业列表：{}",college_id);
        List<Major> majorList = majorService.getMajorByCollegid(college_id);
        return Result.success(majorList);
    }

    /**
     * 根据id查询专业
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询专业")
    public Result<Major> getMajorByid(@PathVariable long id){
        log.info("根据id查询专业：{}",id);
        Major major = majorService.getMajorByid(id);
        return Result.success(major);
    }

    /**
     * 修改专业信息
     * @param majorDto
     * @return
     */
    @PutMapping("/update")
    @ApiOperation("修改专业信息")
    public Result updateMajor(@RequestBody MajorDto majorDto){
        log.info("修改专业信息：{}",majorDto);
        majorService.updateMajor(majorDto);
        return Result.success();
    }

    /**
     * 删除专业信息
     * @param majorDeleteDto
     * @return
     */
    @PostMapping("/delete")
    @ApiOperation("删除专业信息")
    public Result deleteMajor(@RequestBody MajorDeleteDto majorDeleteDto){
        log.info("删除专业信息：{}",majorDeleteDto.getId());
        majorService.deleteMajor(majorDeleteDto.getId());
        return Result.success();
    }

    /**
     * 统计专业数量
     */
    @GetMapping("/count")
    @ApiOperation("统计专业数量")
    public Result<Integer> count(){
        log.info("统计专业数量");
        Integer count = majorService.count();
        return Result.success(count);
    }

    /**
     * 获取专业名称
     */
    @GetMapping("/name/{id}")
    @ApiOperation("获取专业名称")
    public Result<String> getNameById(@PathVariable Long id){
        log.info("获取专业名称：{}",id);
        String name = majorService.getNameById(id);
        return Result.success(name);
    }


    // 1.用debug模式运行一下，前端发个请求试试，首先检查dto（前端传后端）能不能传过来数据，不能看下接口文档是不是dto类打错了

    // 2.如果dto没问题，检查vo（后端传前端）有没有问题，浏览器的开发者模式（F12）看看该请求有没有返回响应，没有就证明VO可能出错了

    // 3.vo出的错基本上就是打错了 ，开启了mybatis的驼峰命名就需要检查跟数据库是否对应

    // 4.以上都没问题。估计就是单纯业务的代码写错了

}
