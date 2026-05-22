package com.mental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mental.entity.Meditation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MeditationMapper extends BaseMapper<Meditation> {
}
