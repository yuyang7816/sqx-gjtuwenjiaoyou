package com.sqx.modules.vipDetails.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.vipDetails.entity.VipDetails;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

/**
 * vip配置 服务类
 * @author wuChang
 * @since 2023-09-14
 */

public interface IVipDetailsService extends IService<VipDetails> {
    /**
     * 新增或修改vip配置
     */
    Result saveVipDetails (VipDetails vipDetails);

    /**
     * 获取改vip配置列表
     */
    IPage<VipDetails> getVipDetailsList(Integer page, Integer limit, VipDetails vipDetails);

    Result deleteVipDetails(Long id);

    Result giveUserVip(Long userId, Integer num);

    Result vipCallback(Long userId,Long vipId, Integer classify);


    Result userBuyVip(Long userId, Long id, Integer classify, HttpServletRequest request) throws Exception;

    Result cancelUserVip(Long userId);
}
