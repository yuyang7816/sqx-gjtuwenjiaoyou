package com.sqx.modules.coin.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.entity.UserCoinBalance;

/**
 * 用户金币余额(UserCoinBalance)表服务接口
 *
 * @author makejava
 * @since 2024-04-11 11:12:06
 */
public interface UserCoinBalanceService extends IService<UserCoinBalance> {

    int insert(UserCoinBalance userCoinBalance);

    UserCoinBalance queryByUserId(Long userId);


    Result editUserCoin(JSONObject params);

    Result queryCoinByUserId(Long userId);

    int addUserCoin(Long userId,Integer coinNum);

}
