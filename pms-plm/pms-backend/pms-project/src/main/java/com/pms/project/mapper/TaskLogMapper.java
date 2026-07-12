package com.pms.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.project.entity.TaskLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskLogMapper extends BaseMapper<TaskLog> {
}