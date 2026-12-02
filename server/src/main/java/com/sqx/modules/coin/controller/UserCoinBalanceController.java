package com.sqx.modules.coin.controller;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 用户金币余额(UserCoinBalance)表控制层
 *
 * @author makejava
 * @since 2024-04-11 11:12:06
 */
@RestController
@RequestMapping("/userCoinBalance")
public class UserCoinBalanceController {
    /**
     * 服务对象
     */
    @Resource
    private UserCoinBalanceService userCoinBalanceService;



    @ApiOperation("修改用户金币余额")
    @PostMapping("/editUserCoin")
    @SysLog(value = "系统修改用户金币余额",type = "1")
    public Result updateUserCoin(@RequestBody JSONObject params){
        Result result = userCoinBalanceService.editUserCoin(params);
        return result;
    }


    @ApiOperation("根据用户id查询用户金币余额")
    @GetMapping("/queryByUserId/{userId}")
    public Result getUserCoinById(@PathVariable Long userId){
        Result result = userCoinBalanceService.queryCoinByUserId(userId);
        return result;
    }


}

