package com.sqx.modules.app.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.form.RechargeFromVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface UserMoneyDetailsService extends IService<UserMoneyDetails> {

    Result queryUserMoneyDetails(Integer page, Integer limit, Long userId,Integer classify,Integer type);

    Double monthIncome(String date,Long userId);

    Double selectSumMoneyByClassifyAndUserId(Long userId,Integer classify,String time,String flag);

    Result selectConsortiaPersonMoney(Integer page,Integer limit, Long consortiaId, Long userId);

    Result selectUserMoneyDetailsUserIdAndByUserId(Integer page,Integer limit,Long userId,Long byUserId,Integer classify);

    BigDecimal selectRefundMoney(Integer flag, String time);

    void setParentMoneyDetails(Long userId, Long parentId, BigDecimal money, Integer userLevel,Integer type);

    BigDecimal sumUserCityMoney(Long userId, int flag, LocalDate now);

    IPage<UserMoneyDetails> balanceDetailed(Integer page, Integer limit, UserMoneyDetails userMoneyDetails, String time);


    Result queryUserMoneyDetails(JSONObject params,Long userId);

    List<Map<String, Object>> queryUserRechargeRecode(Long userId,Integer type,Integer state,Integer classify, String languageType);

    Result rechargeCoinInfo(RechargeFromVO rechargeFromVO);
    Result queryGiftRecor(RechargeFromVO rechargeFromVO);


    int saveUserMoneyDetails(Long userId,String title, String[] titleParam, String content, String[] contentParam, BigDecimal money,Long relationId,Integer type,Integer classfiy,Integer flag);
    int saveUserMoneyDetailsCoin(Long userId,String title,String[] titleParam, String content, String[] contentParam, BigDecimal money,Long relationId,Integer type,Integer classfiy,Integer flag,Integer coin);


    List<Map<String,Object>> queryCoinRecord(Long userId,String userName,String phone,Integer type,String startTime,String endTime, String languageType);


    Result giftRankingList(JSONObject params);

    Result selectTeamList(Integer page,Integer limit,Long userId, String languageType);

    void saveTranslation(UserMoneyDetails userMoneyDetails, String titleCode, String[] titleParams, String contentCode, String[] contentParams);
}
