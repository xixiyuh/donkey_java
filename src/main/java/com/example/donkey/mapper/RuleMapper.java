package com.example.donkey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.donkey.domain.entity.Rule;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RuleMapper extends BaseMapper<Rule> {
}
