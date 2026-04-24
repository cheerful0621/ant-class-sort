package com.ant.service.impl;

import com.ant.dto.MajorDto;
import com.ant.dto.MajorPageQueryDto;
import com.ant.entity.Major;
import com.ant.mapper.MajorMapper;
import com.ant.result.PageResult;
import com.ant.service.MajorService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// 属于service层 作用是：处理真正的业务逻辑，业务层
@Slf4j
@Service
public class MajorServiceImpl implements MajorService {
    @Autowired
    private MajorMapper majorMapper;


    /**
     * 添加专业信息
     * @param majorDto
     */
    @Override
    public void addMajor(MajorDto majorDto) {
        Major major = new Major();

        major.setMajorName(majorDto.getMajor_name());
        major.setMajorCode(majorDto.getMajor_code());
        major.setCollegeId(majorDto.getCollege_id());
        major.setStudyDuration(majorDto.getStudy_duration());
        major.setDescription(majorDto.getDescription());

        major.setCreatedAt(LocalDateTime.now());
        major.setUpdatedAt(LocalDateTime.now());

        log.info("添加专业信息：{}",major);
        majorMapper.insert(major);
    }

    /**
     * 获取专业列表
     * @param majorPageQueryDto
     * @return
     */
    @Override
    public PageResult getMajorList(MajorPageQueryDto majorPageQueryDto) {
        // 需要总记录数total、当前页数据records（实际上是一个list集合里面封装了许多个major类）
        PageHelper.startPage(majorPageQueryDto.getPage(),majorPageQueryDto.getPageSize());
        // 会根据getPage()、getPageSize()属性，来把page数据给他分页
        Page<Major> page = majorMapper.pageQuery(majorPageQueryDto);
        // page类里面有两个属性：total、records
        return new PageResult(page.getTotal(), page.getResult()  );// 我们要的list集合
    }

    /**
     * 根据collegid查询专业列表
     * @param collegId
     * @return
     */
    @Override
    public List<Major> getMajorByCollegid(Long collegId) {
        return majorMapper.getMajorByCollegeId(collegId);
    }

    /**
     * 根据id查询专业信息
     * @param id
     * @return
     */
    @Override
    public Major getMajorByid(long id) {
        return majorMapper.getMajorByid(id);
    }

    /**
     * 修改专业信息
     * @param majorDto
     */
    @Override
    public void updateMajor(MajorDto majorDto) {
        Major major = new Major();

        major.setId(majorDto.getId());
        major.setMajorName(majorDto.getMajor_name());
        major.setMajorCode(majorDto.getMajor_code());
        major.setCollegeId(majorDto.getCollege_id());
        major.setStudyDuration(majorDto.getStudy_duration());
        major.setDescription(majorDto.getDescription());

        major.setUpdatedAt(LocalDateTime.now());
        majorMapper.update(major);
    }

    @Override
    public void deleteMajor(Long id) {
        majorMapper.deleteMajor(id);
    }

    @Override
    public Integer count() {
        return majorMapper.count();
    }

    @Override
    public String getNameById(Long id) {
        return majorMapper.getNameById(id);
    }

    /**
     * 查询专业列表
     * @param majorPageQueryDto
     * @return
    @Override
    public PageResult getMajorList(MajorPageQueryDto majorPageQueryDto) {
        // 开始分页查询
        PageHelper.startPage(majorPageQueryDto.getPage(),majorPageQueryDto.getPageSize());
        // todo pagehelper 帮我们做了哪些事呢？

        Page<Major> page = majorMapper.pageQuery(majorPageQueryDto);
        return new PageResult(page.getTotal(), page.getResult());
    }*/

}
