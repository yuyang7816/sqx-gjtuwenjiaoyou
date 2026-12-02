package com.sqx.modules.game.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.game.entity.Game;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GameDao extends BaseMapper<Game> {

    List<Integer> selectGameGroupGameType();

}
