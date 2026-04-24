package com.ant.service;

import com.ant.dto.CollegesDTO;
import com.ant.dto.CollegesPageQueryDTO;
import com.ant.entity.Colleges;
import com.ant.result.PageResult;
import com.ant.vo.CollegesVO;
import com.github.pagehelper.Page;

public interface CollegesService {
    void add(CollegesDTO dto);


    PageResult pageQuery(CollegesPageQueryDTO dto);

    CollegesVO getById(Long id);

    void update(CollegesDTO dto);

    void delete(Long id);

    int count();

    String getNameById(Long id);
}
