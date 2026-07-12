package com.pms.part.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.part.entity.Part;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PartMapper extends BaseMapper<Part> {
}