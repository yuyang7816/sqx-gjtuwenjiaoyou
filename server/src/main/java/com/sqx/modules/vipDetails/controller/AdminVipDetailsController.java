package com.sqx.modules.vipDetails.controller;

import com.sqx.common.utils.Result;
import com.sqx.modules.vipDetails.entity.VipDetails;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * vip配置-管理端
 *
 * @author wuChang
 * @since 2023-09-14
 */
@RestController
@Api(value = "vip配置-管理端", tags = {"vip配置-管理端"})
@RequestMapping("/admin/vipDetails/")
public class AdminVipDetailsController {
    @Autowired
    private IVipDetailsService iVipDetailsService;

    /**
     * 新增或修改vip配置
     * @param vipDetails vip配置
     * @return
     */
    @ApiOperation("新增或修改vip配置")
    @PostMapping(value = "saveVipDetails")
    public Result saveVipDetails(VipDetails vipDetails) {
        return iVipDetailsService.saveVipDetails(vipDetails);
    }

    /**
     * 获取vip配置列表
     * @param page 第几页
     * @param limit 多少条
     * @param vipDetails
     * @return
     */
    @ApiOperation("获取改vip配置列表")
    @GetMapping(value = "getVipDetailsList")
    public Result getVipDetailsList(Integer page, Integer limit, VipDetails vipDetails) {
        return Result.success().put("data", iVipDetailsService.getVipDetailsList(page, limit, vipDetails));
    }

    /**
     * 删除会员分类
     *
     * @param id 会员id
     * @return
     */
    @ApiOperation("删除会员分类")
    @PostMapping("deleteVipDetails")
    public Result deleteVipDetails(Long id) {
        return iVipDetailsService.deleteVipDetails(id);
    }

    /**
     * 赠送用户会员
     *
     * @param userId 用户id
     * @param num    赠送天数
     * @return
     */
    @ApiOperation("赠送用户会员")
    @PostMapping("giveUserVip")
    public Result giveUserVip(Long userId, Integer num) {
        return iVipDetailsService.giveUserVip(userId, num);
    }
    @ApiOperation("取消用户会员")
    @PostMapping("cancelUserVip")
    public Result cancelUserVip(Long userId) {
        return iVipDetailsService.cancelUserVip(userId);
    }
}
