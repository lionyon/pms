package com.pms.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.document.entity.DocumentAccessLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentAccessLogMapper extends BaseMapper<DocumentAccessLog> {
}