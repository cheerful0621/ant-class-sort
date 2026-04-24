package com.ant.service;

import com.ant.dto.MajorDto;
import com.ant.dto.MajorPageQueryDto;
import com.ant.entity.Major;
import com.ant.result.PageResult;

import java.util.List;

public interface MajorService {
    /**
     * 添加专业信息
     * @param majorDto
     */
    void addMajor(MajorDto majorDto);


    /**
     * 获取专业列表
     * @param majorPageQueryDto
     * @return
     */
    PageResult getMajorList(MajorPageQueryDto majorPageQueryDto);

    /**
     * 根据学院id查询专业列表
     * @param collegId
     * @return
     */
    List<Major> getMajorByCollegid(Long collegId);

    /**
     * 根据id查询专业信息
     * @param id
     * @return
     */
    Major getMajorByid(long id);

    /**
     * 修改专业信息
     * @param majorDto
     */
    void updateMajor(MajorDto majorDto);

    /**
     * 删除专业信息
     * @param id
     */
    void deleteMajor(Long id);

    /**
     * 获取专业数量
     * @return
     */
    Integer count();

    /**
     * 根据id查询专业名称
     * @param id
     * @return
     */
    String getNameById(Long id);
}
