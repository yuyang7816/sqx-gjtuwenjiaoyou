package com.sqx.modules.vipDetails.controller;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.vipDetails.entity.VipDetails;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * vip配置-用户端
 *
 * @author wuChang
 * @since 2023-09-14
 */
@RestController
@Api(value = "vip配置-用户端", tags = {"vip配置-用户端"})
@RequestMapping("/app/vipDetails/")
public class AppVipDetailsController {
    @Autowired
    private IVipDetailsService iVipDetailsService;

    /**
     * 获取vip配置列表
     * @param page 第几页
     * @param limit 多少条
     * @param vipDetails vip配置
     * @return
     */
    @ApiOperation("获取改vip配置列表")
    @GetMapping(value = "getVipDetailsList")
    public Result getVipDetailsList(Integer page, Integer limit, VipDetails vipDetails) {
        vipDetails.setIsEnable(1);
        return Result.success().put("data", iVipDetailsService.getVipDetailsList(page, limit, vipDetails));
    }
    /**
     * @param id       关联id(如果是购买会员则是会员类型id)
     * @param classify 支付方式 0余额支付 1app  2 小程序支付  3公众号支付 4支付宝APP支付 5支付宝H5支付
     * @return
     * @throws Exception
     */
    @Login
    @ApiOperation("用户购买vip")
    @PostMapping("userBuyVip")
    public Result userBuyVip(@RequestAttribute("userId") Long userId, Long id, Integer classify, HttpServletRequest request) throws Exception {
        return iVipDetailsService.userBuyVip(userId, id, classify,request);
    }


}
