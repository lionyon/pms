package com.pms.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.entity.SysDept;
import com.pms.system.mapper.SysDeptMapper;
import com.pms.system.vo.DeptVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> {

    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private RedisUtils redisUtils;

    public List<DeptVO> getDeptTree() {
        List<SysDept> depts = deptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getStatus, 0)
                .orderByAsc(SysDept::getSort));
        if (depts == null || depts.isEmpty()) {
            return new ArrayList<>();
        }
        List<DeptVO> deptVOs = depts.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildDeptTree(deptVOs);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createDept(SysDept dept) {
        if (dept == null) {
            throw new BusinessException("参数不能为空");
        }
        deptMapper.insert(dept);
        redisUtils.delete(Constants.SYS_DEPT_KEY);
        log.info("Dept created: {}", dept.getDeptName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDept(SysDept dept) {
        if (dept == null || dept.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        deptMapper.updateById(dept);
        redisUtils.delete(Constants.SYS_DEPT_KEY);
        log.info("Dept updated: {}", dept.getDeptName());
    }

    private List<DeptVO> buildDeptTree(List<DeptVO> deptVOs) {
        List<DeptVO> roots = deptVOs.stream().filter(d -> d.getParentId() == null || d.getParentId() == 0L).collect(Collectors.toList());
        for (DeptVO root : roots) {
            fillChildren(root, deptVOs);
        }
        return roots;
    }

    private void fillChildren(DeptVO parent, List<DeptVO> all) {
        List<DeptVO> children = all.stream().filter(d -> parent.getId().equals(d.getParentId())).collect(Collectors.toList());
        if (!children.isEmpty()) {
            parent.setChildren(children);
            for (DeptVO child : children) {
                fillChildren(child, all);
            }
        }
    }

    private DeptVO convertToVO(SysDept dept) {
        if (dept == null) {
            return null;
        }
        DeptVO vo = new DeptVO();
        BeanUtil.copyProperties(dept, vo);
        return vo;
    }
}