package com.sqx.modules.app.dao;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserMoneyDetailsDao extends BaseMapper<UserMoneyDetails> {

    Double monthIncome(@Param("date") String date,@Param("userId") Long userId);

    Double selectMyProfit(Long userId);

    Double selectSumMoneyByClassifyAndUserId(Long userId,Integer classify,String time,String flag);

    IPage<UserEntity> selectConsortiaPersonMoney(Page<UserEntity> page, Long consortiaId, Long userId);

    IPage<UserMoneyDetails> selectUserMoneyDetailsUserIdAndByUserId(Page<UserMoneyDetails> page,Long userId,Long byUserId,Integer classify);

    BigDecimal selectRefundMoney(Integer flag, String time);

    BigDecimal sumUserCityMoney(@Param("userId") Long userId, @Param("flag") int flag, @Param("time") LocalDate time);

    IPage<UserMoneyDetails> balanceDetailed(@Param("pages") IPage<UserMoneyDetails> pages, @Param("userMoneyDetails") UserMoneyDetails userMoneyDetails, @Param("time") String time);

    List<UserMoneyDetails> userMoneyDetailes(@Param("userId")Long userId, @Param("languageType") String languageType);



    List<Map<String, Object>> queryUserRechargeRecode(@Param("userId")Long userId,@Param("type")Integer type,@Param("state")Integer state,@Param("classify")Integer classify, @Param("languageType") String languageType);

    List<Map<String, Object>> queryAllUserRecjatgeRecode(@Param("userName")String userName,@Param("phone")String phone,
                                                         @Param("type") Integer type,@Param("startTime")String startTime,
                                                         @Param("endTime")String endTime);

    List<Map<String, Object>> queryGiftRecor(@Param("userName")String userName,@Param("phone")String phone,
                                             @Param("type") Integer type,@Param("startTime")String startTime,
                                             @Param("endTime")String endTime);


    List<Map<String,Object>> queryCoinRecord(@Param("userId")Long userId,
                                             @Param("userName")String userName,
                                             @Param("phone")String phone,
                                             @Param("type")Integer type,
                                             @Param("startTime")String startTime,
                                             @Param("endTime")String endTime,
                                             @Param("languageType") String languageType
    );

    List<Map<String, Object>> giftRankingList(@Param("type")Integer type, @Param("userId")Long userId,
                                              @Param("userName")String userName, @Param("phone")String phone);

    IPage<Map<String, Object>> selectTeamList(Page<Map<String,Object>> page,Long userId, @Param("languageType") String languageType);

}
