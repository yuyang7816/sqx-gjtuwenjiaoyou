package com.sqx.modules.gift.controller;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.utils.Result;
import com.sqx.modules.gift.service.TalkGiftService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/22 9:54
 */

@RestController
@RequestMapping("/talkGift")
public class TalkGiftController {

    @Resource
    private TalkGiftService talkGiftService;

    @ApiOperation("查询动态礼物榜单")
    @PostMapping("/queryList")
    public Result queryTalkGifts(@RequestBody JSONObject params){
        Result result = talkGiftService.queryTalkGiftList(params);
        return result;
    }
}
