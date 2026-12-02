package com.sqx.modules.app.controller;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.form.RechargeFromVO;
import com.sqx.modules.app.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Details")
@AllArgsConstructor
@Api("钱包明细")
public class UserMoneyDetailsController {
    private UserMoneyDetailsService userMoneyDetailsService;
    private UserService userService;

    @ApiOperation("钱包明细")
    @GetMapping("/queryUserMoneyDetails")
    public Result queryUserMoneyDetails(Integer page, Integer limit, Long userId,Integer classify,Integer type) {

        return userMoneyDetailsService.queryUserMoneyDetails(page, limit, userId,classify,type);
    }

    /**
     * 后台查询用户充值记录
     * @param rechargeFromVO
     * @return
     */
    @ApiOperation("后台查询用户充值记录")
    @PostMapping("/rechargeRecord")
    public Result rechargeCoinInfo(@RequestBody RechargeFromVO rechargeFromVO){
        Result result = userMoneyDetailsService.rechargeCoinInfo(rechargeFromVO);
        return result;
    }

    /**
     * 后台查询用户打赏记录
     * @param rechargeFromVO
     * @return
     */
    @ApiOperation("后台查询用户打赏记录")
    @PostMapping("/queryGiftRecor")
    public Result queryGiftRecor(@RequestBody RechargeFromVO rechargeFromVO){
        Result result = userMoneyDetailsService.queryGiftRecor(rechargeFromVO);
        return result;
    }

    @GetMapping("/selectTeamUserList")
    @ApiOperation("获取团队列表")
    public Result selectTeamUserList(Long userId, Integer page, Integer limit, Integer type) {
        UserEntity user = userService.selectUserById(userId);
        return userService.selectTeamUserList(page, limit, user.getInvitationCode(), type, user.getUserId());
    }

}
