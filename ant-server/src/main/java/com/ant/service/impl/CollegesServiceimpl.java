package com.ant.service.impl;

import com.ant.dto.CollegesDTO;
import com.ant.dto.CollegesPageQueryDTO;
import com.ant.entity.Colleges;
import com.ant.mapper.CollegesMapper;
import com.ant.result.PageResult;
import com.ant.service.CollegesService;
import com.ant.vo.CollegesVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class CollegesServiceimpl implements CollegesService {

    @Autowired
    private CollegesMapper collagesmapper;

    @Override
    public void add(CollegesDTO dto) {
        Colleges colleges = new Colleges();

        // 将dto对象的属性复制到colleges实体对象中
        BeanUtils.copyProperties(dto, colleges);
        colleges.setCreatedAt(LocalDateTime.now());
        colleges.setUpdatedAt(LocalDateTime.now());

        collagesmapper.add(colleges);
        log.info("添加学院成功");
    }

    @Override
    public PageResult pageQuery(CollegesPageQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getPageSize());
        Page<Colleges> page = collagesmapper.pageQuery(dto.getCollege_name());
        return new PageResult(page.getTotal(),page.getResult());
    }

    @Override
    public CollegesVO getById(Long id) {
        Colleges colleges = collagesmapper.getById(id);
        CollegesVO collegesVO = new CollegesVO();
        BeanUtils.copyProperties(colleges, collegesVO);
        log.info("查询学院成功");
        return collegesVO;
    }

    @Override
    public void update(CollegesDTO dto) {
        collagesmapper.delete(dto.getId());
        Colleges colleges = new Colleges();
        BeanUtils.copyProperties(dto, colleges);
        colleges.setUpdatedAt(LocalDateTime.now());
        colleges.setCreatedAt(LocalDateTime.now());
        collagesmapper.add(colleges);
        log.info("更新学院成功");
    }

    @Override
    public void delete(Long id) {
        collagesmapper.delete(id);
        log.info("删除学院成功");
    }

    @Override
    public int count() {
        return collagesmapper.count();
    }

    @Override
    public String getNameById(Long id) {
        return collagesmapper.getNameById(id);
    }


}
