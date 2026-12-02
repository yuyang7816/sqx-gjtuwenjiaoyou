package com.sqx.modules.app.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.entity.dto.DistributionInfoDTO;
import org.springframework.web.bind.annotation.RequestAttribute;

import java.math.BigDecimal;

public interface UserMoneyService extends IService<UserMoney> {

    UserMoney selectUserMoneyByUserId(Long userId);

    void updateMoney(int i, Long userId, double money);

    Double selectMyProfit(Long userId);


    Result profitDetailed(@RequestAttribute Long userId, IPage ipage);
    /**
     * 给用户上级分成
     * @param money
     * @param userId 用户id
     * @param type 1用户购买会员 2用户发布次数 3店铺入驻费用 5达人认证
     */
    void rateParentUserMoney(BigDecimal money, Long userId, Integer type);

    DistributionInfoDTO divideMoneyByRate(BigDecimal money, Long userId, Integer type);

    BigDecimal sumRateMoney(Long userId, Integer type);

    Result buyCoin(Long userId, JSONObject params);

}
