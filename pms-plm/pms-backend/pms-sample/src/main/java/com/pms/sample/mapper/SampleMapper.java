package com.pms.sample.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.sample.entity.Sample;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SampleMapper extends BaseMapper<Sample> {
}