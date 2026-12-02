package com.sqx.modules.gift.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.gift.entity.TalkGift;
import com.sqx.modules.gift.entity.vo.TalkDataVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * (TalkGift)表数据库访问层
 *
 * @author makejava
 * @since 2024-04-10 15:18:59
 */
@Mapper
public interface TalkGiftDao extends BaseMapper<TalkGift> {



    List<Map<String,Object>> queryByTalkInd(@Param("talkId")Integer talkId);


    List<Map<String,Object>> queryTalkGiftDetails(@Param("talkId")Integer talkId,@Param("sendUserName")String sendUserName,
                                                  @Param("popularValue")Integer popularValue,@Param("giftName")String giftName,@Param("sort")Integer sort);


    TalkDataVO queryTotalData(@Param("talkId")Integer talkId);

}

