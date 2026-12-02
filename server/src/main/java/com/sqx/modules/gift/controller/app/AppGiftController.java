package com.sqx.modules.gift.controller.app;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.gift.entity.GiftUser;
import com.sqx.modules.gift.service.GiftService;
import com.sqx.modules.gift.service.GiftUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/app/gift")
@Api(value = "用户端-礼物", tags = {"用户端-礼物"})
public class AppGiftController {

    @Autowired
    private GiftService giftService;
    @Autowired
    private GiftUserService giftUserService;
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;

    @GetMapping("/selectGiftList")
    @ApiOperation("查询礼物列表")
    public Result selectGiftList(Integer status,String giftName){
        return Result.success().put("data",giftService.selectGiftList(status, giftName));
    }

    @Login
    @PostMapping("/selectGiftUser")
    @ApiOperation("查询用户收到礼物列表")
    public Result selectGiftUser(@RequestBody JSONObject params,HttpServletRequest request){
        String token = request.getHeader("token");
        String userId = jwtUtils.getClaimByToken(token).getSubject();
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isEmpty(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        return giftUserService.selectGiftUser(pageNum,pageSize, Long.valueOf(userId),null,null,null,null,null,null);
    }

    @Login
    @PostMapping("/selectGiftSendUser")
    @ApiOperation("查询用户发出的礼物列表")
    public Result selectGiftSendUser(@RequestAttribute Long userId,@RequestBody JSONObject params){
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isEmpty(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        return giftUserService.selectGiftUser(pageNum,pageSize,null, Long.valueOf(userId),null,null,null,null,null);
    }


    @Login
    @PostMapping("/sendGift")
    @ApiOperation("赠送礼物")
    @SysLog(value = "赠送礼物",type = "2")
    public Result sendGift(@RequestAttribute Long userId, @RequestBody GiftUser giftUser){
        giftUser.setSendUserId(userId);
        return giftUserService.sendGift(giftUser);
    }



    @ApiOperation("赠送礼物开启聊天")
    @PostMapping("/giftUnlockChat")
    public Result sendGiftUnlock(@RequestBody JSONObject params){
        return null;
    }



    @GetMapping("/selectConsumptionList")
    @ApiOperation("消费榜单")
    public Result selectConsumptionList(Integer page,Integer limit,Integer type,String userName,String phone){
        return giftUserService.selectConsumptionList(page, limit, type,userName,phone);
    }


    @GetMapping("/selectIncomeList")
    @ApiOperation("收入榜单")
    public Result selectIncomeList(Integer page,Integer limit,Integer type,String userName,String phone){
        return giftUserService.selectIncomeList(page, limit, type,userName,phone);
    }


    @GetMapping("/selectGiftUserListByTalkId")
    @ApiOperation("礼物打赏列表根据动态id")
    public Result selectGiftUserListByTalkId(Integer page,Integer limit,Long talkId){
        return giftUserService.selectGiftUserListByTalkId(page, limit, talkId);
    }

}
