package com.pms.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.project.entity.ProjectMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProjectMemberMapper extends BaseMapper<ProjectMember> {
}