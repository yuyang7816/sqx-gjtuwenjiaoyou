package com.sqx.modules.coin.controller.app;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.coin.service.CoinTypeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/11 10:34
 */
@RestController
@RequestMapping("/app/coin")
public class AppCoinTypeController {

    @Resource
    private CoinTypeService coinTypeService;


    /**
     * app查询充值金币类型
     * @return
     */
    @Login
    @ApiOperation("app查询充值金币类型")
    @GetMapping("/query")
    public Result queryCoinType(){
        Result result = coinTypeService.appQuery();
        return result;
    }

    /**
     * app查询充值记录
     * @param userId
     * @return
     */
    @Login
    @ApiOperation("app查询充值记录")
    @PostMapping("/queryRecord")
    public Result queryRecharge(HttpServletRequest request, @RequestAttribute Long userId, @RequestBody JSONObject params){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        params.put("languageType", languageType);
        Result result = coinTypeService.queryRecharge(userId,params);
        return result;
    }

    /**
     * 礼物赠送记录
     * @param userId
     * @return
     */
    @Login
    @ApiOperation("礼物赠送记录")
    @PostMapping("/sendGiftRecord")
    public Result querySendGiftRecord(HttpServletRequest request, @RequestAttribute Long userId,@RequestBody JSONObject params){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        params.put("languageType", languageType);
        Result result = coinTypeService.querySendGiftRecord(userId,params);
        return result;
    }

    @Login
    @ApiOperation("用户金币余额")
    @GetMapping("/userBlanace")
    public Result queryUserCoinBlanace(@RequestAttribute Long userId){
        Result result = coinTypeService.querUserBlanace(userId);
        return result;

    }
}
