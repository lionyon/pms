package com.pms.cost.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.cost.entity.Budget;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
}