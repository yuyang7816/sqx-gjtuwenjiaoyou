package com.sqx.modules.gift.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.gift.entity.Gift;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GiftDao extends BaseMapper<Gift> {

    List<Gift> selectAllGiftList(@Param("status") Integer status,@Param("giftName") String giftName);
}
