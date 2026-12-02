package com.sqx.modules.gift.controller.app;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.gift.entity.TalkGift;
import com.sqx.modules.gift.service.TalkGiftService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @description：TODO 动态礼物相关接口
 * @author： qiao
 * @create： 2024/4/10 15:23
 */
@RestController
@RequestMapping("/app/taklGift")
public class AppTalkGiftController {

    @Resource
    private TalkGiftService talkGiftService;


    /**
     * 赠送动态礼物
     * @param talkGift
     * @return
     */
    @Login
    @ApiOperation("赠送动态礼物")
    @PostMapping("/sendGift")
    @SysLog(value = "赠送动态礼物",type = "2")
    public Result sendTalkGift(@RequestBody TalkGift talkGift){
        Result insert = talkGiftService.insert(talkGift);
        return insert;
    }


    /**
     * 查询动态礼物榜单
     * @param id
     * @return
     */
    @ApiOperation("查询动态礼物榜单")
    @PostMapping("/queryTalkGift")
    public Result getTalkGiftList(@RequestBody JSONObject params){
        Result result = talkGiftService.queryTalkGiftById(params);
        return result;
    }

    /**
     * 查询动态礼物榜单详情
     * @param id
     * @return
     */
    @ApiOperation("查询动态礼物榜单详情")
    @PostMapping("/queryTalkGiftDetails")
    public Result queryTalkGiftDetails(@RequestBody JSONObject params){
        Result result = talkGiftService.queryTalkGiftDetails(params);
        return result;
    }

}
