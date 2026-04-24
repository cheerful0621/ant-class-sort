package com.ant.controller.admin;


import com.ant.dto.CollegesDTO;
import com.ant.dto.CollegesPageQueryDTO;
import com.ant.entity.Colleges;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.CollegesService;
import com.ant.vo.CollegesVO;
import com.github.pagehelper.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/college")
@Slf4j
public class CollegesController {
    @Autowired
    private CollegesService collegesService;

    @PostMapping("/add")
    public Result<String> add(@RequestBody CollegesDTO dto) {
        collegesService.add(dto);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult> page(CollegesPageQueryDTO dto) {
        PageResult pageResult = collegesService.pageQuery(dto);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<CollegesVO> getById(@PathVariable Long id) {
        CollegesVO colleges = collegesService.getById(id);
        return Result.success(colleges);
    }

    @PutMapping("/update")
    public Result update(@RequestBody CollegesDTO dto) {
        collegesService.update(dto);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result delete(@RequestBody Map<String, Object> params) {
        Long id = ((Number) params.get("id")).longValue();
        collegesService.delete(id);
        return Result.success();
    }

    /**
     * 获取学院数量
     */
    @GetMapping("/count")
    public Result<Integer> count() {
        log.info("统计学院数量");
        int count = collegesService.count();
        return Result.success(count);
    }

    /**
     * 根据id查询学院名称
     */
    @GetMapping("/name/{id}")
    public Result<String> getNameById(@PathVariable Long id) {
        String name = collegesService.getNameById(id);
        return Result.success(name);
    }
}
