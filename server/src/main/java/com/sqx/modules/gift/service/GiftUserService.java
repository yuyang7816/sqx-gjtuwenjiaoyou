package com.sqx.modules.gift.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.gift.entity.GiftUser;

public interface GiftUserService extends IService<GiftUser> {

    Result selectGiftUser(Integer page, Integer limit, Long userId,Long sendUserId,String userName,String phone,String sendUserName,String sendPhone,String giftName);

    Result sendGift(GiftUser giftUser);


    Result giftUnlockChar(JSONObject params);


    Result giftRankingList(JSONObject params);

    Result selectConsumptionList(Integer page, Integer limit,Integer type,String userName,String phone);

    Result selectIncomeList(Integer page, Integer limit,Integer type,String userName,String phone);

    Result selectGiftUserListByTalkId(Integer page, Integer limit,Long talkId);

}
